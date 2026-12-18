package com.campus.lostfound.controller;

import com.campus.lostfound.common.R;
import com.campus.lostfound.dto.AuditDTO;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.security.LoginUser;
import com.campus.lostfound.security.UserContext;
import com.campus.lostfound.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AuditController {

    private final ItemService itemService;

    @PutMapping("/item/{id}/status")
    public R<Void> changeStatus(@PathVariable Long id, @RequestParam String status) {
        itemService.changeStatus(id, status);
        return R.ok("操作成功", null);
    }
}
