package com.campus.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostfound.common.BusinessException;
import com.campus.lostfound.dto.ClaimDTO;
import com.campus.lostfound.dto.PageDTO;
import com.campus.lostfound.entity.AuditRecord;
import com.campus.lostfound.entity.Claim;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.Message;
import com.campus.lostfound.mapper.AuditRecordMapper;
import com.campus.lostfound.mapper.ClaimMapper;
import com.campus.lostfound.mapper.ItemMapper;
import com.campus.lostfound.mapper.MessageMapper;
import com.campus.lostfound.service.ClaimService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClaimServiceImpl implements ClaimService {

    private final ClaimMapper claimMapper;
    private final ItemMapper itemMapper;
    private final AuditRecordMapper auditRecordMapper;
    private final MessageMapper messageMapper;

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
                .eq(Claim::getStatus, "pending"));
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
}
