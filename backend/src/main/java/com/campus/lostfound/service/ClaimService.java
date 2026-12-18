package com.campus.lostfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostfound.dto.ClaimDTO;
import com.campus.lostfound.dto.PageDTO;
import com.campus.lostfound.entity.Claim;

public interface ClaimService {
    void submit(ClaimDTO dto, Long userId);
    Page<Claim> myClaims(PageDTO dto, Long userId);
    Page<Claim> page(PageDTO dto);
    void audit(Long id, String result, String opinion, Long auditorId);
}
