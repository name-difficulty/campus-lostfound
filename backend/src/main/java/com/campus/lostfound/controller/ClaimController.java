package com.campus.lostfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostfound.common.R;
import com.campus.lostfound.dto.ClaimDTO;
import com.campus.lostfound.dto.FollowupReplyDTO;
import com.campus.lostfound.dto.PageDTO;
import com.campus.lostfound.entity.Claim;
import com.campus.lostfound.entity.ClaimFollowup;
import com.campus.lostfound.security.LoginUser;
import com.campus.lostfound.security.UserContext;
import com.campus.lostfound.service.ClaimService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/claim")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;

    @PostMapping
    public R<Void> submit(@Valid @RequestBody ClaimDTO dto) {
        LoginUser current = UserContext.get();
        claimService.submit(dto, current.getUserId());
        return R.ok("认领申请已提交，请等待审核", null);
    }

    @GetMapping("/my")
    public R<Page<Claim>> myClaims(PageDTO dto) {
        LoginUser current = UserContext.get();
        return R.ok(claimService.myClaims(dto, current.getUserId()));
    }

    @GetMapping("/{id}/followups")
    public R<List<ClaimFollowup>> followups(@PathVariable Long id) {
        LoginUser current = UserContext.get();
        return R.ok(claimService.followups(id, current));
    }

    @PutMapping("/followup/{followupId}/reply")
    public R<Void> replyFollowup(@PathVariable Long followupId, @Valid @RequestBody FollowupReplyDTO dto) {
        LoginUser current = UserContext.get();
        claimService.replyFollowup(followupId, dto.getReply(), current.getUserId());
        return R.ok("回复成功", null);
    }
}
