package com.campus.lostfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostfound.dto.PageDTO;
import com.campus.lostfound.entity.User;

public interface UserService {
    User getById(Long id);
    Page<User> page(PageDTO dto);
    void updateStatus(Long id, Integer status);
    void changePassword(Long userId, String oldPassword, String newPassword);
}
