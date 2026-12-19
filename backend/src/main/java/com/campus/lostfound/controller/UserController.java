package com.campus.lostfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostfound.common.R;
import com.campus.lostfound.dto.ChangePasswordDTO;
import com.campus.lostfound.dto.PageDTO;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.security.LoginUser;
import com.campus.lostfound.security.UserContext;
import com.campus.lostfound.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/user/info")
    public R<User> info() {
        LoginUser current = UserContext.get();
        return R.ok(userService.getById(current.getUserId()));
    }

    @PutMapping("/user/password")
    public R<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto) {
        LoginUser current = UserContext.get();
        userService.changePassword(current.getUserId(), dto.getOldPassword(), dto.getNewPassword());
        return R.ok("密码修改成功", null);
    }

    @GetMapping("/admin/user/list")
    public R<Page<User>> list(PageDTO dto) {
        return R.ok(userService.page(dto));
    }

    @PutMapping("/admin/user/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return R.ok("操作成功", null);
    }
}
