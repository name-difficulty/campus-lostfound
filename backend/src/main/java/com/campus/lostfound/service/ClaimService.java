package com.campus.lostfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostfound.dto.ClaimDTO;
import com.campus.lostfound.dto.PageDTO;
import com.campus.lostfound.entity.Claim;
import com.campus.lostfound.entity.ClaimFollowup;
import com.campus.lostfound.security.LoginUser;

import java.util.List;

public interface ClaimService {
    void submit(ClaimDTO dto, Long userId);
    Page<Claim> myClaims(PageDTO dto, Long userId);
    Page<Claim> page(PageDTO dto);
    void audit(Long id, String result, String opinion, Long auditorId);
    void followup(Long claimId, String content, Long auditorId);
    void replyFollowup(Long followupId, String reply, Long userId);
    List<ClaimFollowup> followups(Long claimId, LoginUser current);
}
