package com.campus.lostfound.service;

import com.campus.lostfound.dto.LoginDTO;
import com.campus.lostfound.dto.RegisterDTO;
import com.campus.lostfound.vo.LoginVO;

public interface AuthService {
    LoginVO login(LoginDTO dto);
    void register(RegisterDTO dto);
}
