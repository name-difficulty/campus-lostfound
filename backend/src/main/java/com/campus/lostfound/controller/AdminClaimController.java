package com.campus.lostfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostfound.common.R;
import com.campus.lostfound.dto.AuditDTO;
import com.campus.lostfound.dto.FollowupDTO;
import com.campus.lostfound.dto.PageDTO;
import com.campus.lostfound.entity.Claim;
import com.campus.lostfound.security.LoginUser;
import com.campus.lostfound.security.UserContext;
import com.campus.lostfound.service.ClaimService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/claim")
@RequiredArgsConstructor
public class AdminClaimController {

    private final ClaimService claimService;

    @GetMapping("/list")
    public R<Page<Claim>> list(PageDTO dto) {
        return R.ok(claimService.page(dto));
    }

    @PutMapping("/{id}/audit")
    public R<Void> audit(@PathVariable Long id, @Valid @RequestBody AuditDTO dto) {
        LoginUser current = UserContext.get();
        claimService.audit(id, dto.getResult(), dto.getOpinion(), current.getUserId());
        return R.ok("审核完成", null);
    }

    @PutMapping("/{id}/followup")
    public R<Void> followup(@PathVariable Long id, @Valid @RequestBody FollowupDTO dto) {
        LoginUser current = UserContext.get();
        claimService.followup(id, dto.getContent(), current.getUserId());
        return R.ok("已发送追问", null);
    }
}
