package com.campus.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostfound.common.BusinessException;
import com.campus.lostfound.dto.ClaimDTO;
import com.campus.lostfound.dto.PageDTO;
import com.campus.lostfound.entity.AuditRecord;
import com.campus.lostfound.entity.Claim;
import com.campus.lostfound.entity.ClaimFollowup;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.Message;
import com.campus.lostfound.mapper.AuditRecordMapper;
import com.campus.lostfound.mapper.ClaimFollowupMapper;
import com.campus.lostfound.mapper.ClaimMapper;
import com.campus.lostfound.mapper.ItemMapper;
import com.campus.lostfound.mapper.MessageMapper;
import com.campus.lostfound.security.LoginUser;
import com.campus.lostfound.service.ClaimService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClaimServiceImpl implements ClaimService {

    private final ClaimMapper claimMapper;
    private final ItemMapper itemMapper;
    private final AuditRecordMapper auditRecordMapper;
    private final MessageMapper messageMapper;
    private final ClaimFollowupMapper followupMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(ClaimDTO dto, Long userId) {
        Item item = itemMapper.selectById(dto.getItemId());
        if (item == null) {
            throw new BusinessException("启事不存在");
        }
        if (!"found".equals(item.getType())) {
            throw new BusinessException("只能对招领启事提交认领");
        }
        Long exists = claimMapper.selectCount(new LambdaQueryWrapper<Claim>()
                .eq(Claim::getItemId, dto.getItemId())
                .eq(Claim::getClaimantId, userId)
                .in(Claim::getStatus, "pending", "querying"));
        if (exists != null && exists > 0) {
            throw new BusinessException("您已提交认领申请，请等待审核");
        }
        Claim claim = new Claim();
        claim.setItemId(dto.getItemId());
        claim.setClaimantId(userId);
        claim.setFeatureDesc(dto.getFeatureDesc());
        claim.setContactInfo(dto.getContactInfo());
        claim.setStatus("pending");
        claimMapper.insert(claim);
    }

    @Override
    public Page<Claim> myClaims(PageDTO dto, Long userId) {
        Page<Claim> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        return claimMapper.selectPage(page, new LambdaQueryWrapper<Claim>()
                .eq(Claim::getClaimantId, userId)
                .orderByDesc(Claim::getCreateTime));
    }

    @Override
    public Page<Claim> page(PageDTO dto) {
        Page<Claim> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<Claim> qw = new LambdaQueryWrapper<>();
        if (dto.getKeyword() != null && !dto.getKeyword().isBlank()) {
            qw.like(Claim::getFeatureDesc, dto.getKeyword());
        }
        qw.orderByDesc(Claim::getCreateTime);
        return claimMapper.selectPage(page, qw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, String result, String opinion, Long auditorId) {
        Claim claim = claimMapper.selectById(id);
        if (claim == null) {
            throw new BusinessException("认领申请不存在");
        }
        if ("querying".equals(claim.getStatus())) {
            throw new BusinessException("该申请正在追问中，请等待申请人回复后再审核");
        }
        if (!"pending".equals(claim.getStatus())) {
            throw new BusinessException("该申请已处理");
        }
        claim.setStatus(result);
        claimMapper.updateById(claim);

        AuditRecord record = new AuditRecord();
        record.setClaimId(id);
        record.setAuditorId(auditorId);
        record.setResult(result);
        record.setOpinion(opinion);
        auditRecordMapper.insert(record);

        if ("approved".equals(result)) {
            Item item = itemMapper.selectById(claim.getItemId());
            if (item != null) {
                item.setStatus("claimed");
                itemMapper.updateById(item);
            }
        }

        Message msg = new Message();
        msg.setUserId(claim.getClaimantId());
        msg.setTitle("认领审核结果");
        msg.setContent("您的认领申请已" + ("approved".equals(result) ? "通过，请联系管理员线下领取" : "驳回：" + opinion));
        msg.setIsRead(0);
        msg.setRelatedId(id);
        messageMapper.insert(msg);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void followup(Long claimId, String content, Long auditorId) {
        Claim claim = claimMapper.selectById(claimId);
        if (claim == null) {
            throw new BusinessException("认领申请不存在");
        }
        if (!"pending".equals(claim.getStatus()) && !"querying".equals(claim.getStatus())) {
            throw new BusinessException("该申请已处理，无法追问");
        }
        Long unanswered = followupMapper.selectCount(new LambdaQueryWrapper<ClaimFollowup>()
                .eq(ClaimFollowup::getClaimId, claimId)
                .isNull(ClaimFollowup::getReply));
        if (unanswered != null && unanswered > 0) {
            throw new BusinessException("已有待申请人回复的追问，请等待回复后再追问");
        }
        String question = content.trim();
        ClaimFollowup followup = new ClaimFollowup();
        followup.setClaimId(claimId);
        followup.setAuditorId(auditorId);
        followup.setQuestion(question);
        followupMapper.insert(followup);

        claim.setStatus("querying");
        claimMapper.updateById(claim);

        Message msg = new Message();
        msg.setUserId(claim.getClaimantId());
        msg.setTitle("认领审核追问");
        msg.setContent("管理员对您的认领申请（#" + claimId + "）提出追问：" + question
                + " 请到「我的认领」中回复，回复后将继续审核。");
        msg.setIsRead(0);
        msg.setRelatedId(claimId);
        messageMapper.insert(msg);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replyFollowup(Long followupId, String reply, Long userId) {
        ClaimFollowup followup = followupMapper.selectById(followupId);
        if (followup == null) {
            throw new BusinessException("追问记录不存在");
        }
        Claim claim = claimMapper.selectById(followup.getClaimId());
        if (claim == null) {
            throw new BusinessException("认领申请不存在");
        }
        if (!claim.getClaimantId().equals(userId)) {
            throw new BusinessException(403, "只能回复自己的认领追问");
        }
        if (followup.getReply() != null) {
            throw new BusinessException("该追问已回复，请勿重复提交");
        }
        if (!"querying".equals(claim.getStatus())) {
            throw new BusinessException("当前状态不可回复追问");
        }
        String content = reply.trim();
        followup.setReply(content);
        followup.setReplyTime(LocalDateTime.now());
        followupMapper.updateById(followup);

        claim.setStatus("pending");
        claimMapper.updateById(claim);

        Message msg = new Message();
        msg.setUserId(followup.getAuditorId());
        msg.setTitle("认领追问已回复");
        msg.setContent("申请人对认领申请（#" + claim.getId() + "）的追问已回复：" + content + " 请继续审核。");
        msg.setIsRead(0);
        msg.setRelatedId(claim.getId());
        messageMapper.insert(msg);
    }

    @Override
    public List<ClaimFollowup> followups(Long claimId, LoginUser current) {
        Claim claim = claimMapper.selectById(claimId);
        if (claim == null) {
            throw new BusinessException("认领申请不存在");
        }
        boolean isAdmin = "admin".equals(current.getRole());
        if (!isAdmin && !claim.getClaimantId().equals(current.getUserId())) {
            throw new BusinessException(403, "无权查看该认领申请的追问记录");
        }
        return followupMapper.selectList(new LambdaQueryWrapper<ClaimFollowup>()
                .eq(ClaimFollowup::getClaimId, claimId)
                .orderByAsc(ClaimFollowup::getCreateTime)
                .orderByAsc(ClaimFollowup::getId));
    }
}
