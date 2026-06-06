package com.book.management.service;

import com.book.management.dto.LoginDTO;
import com.book.management.vo.LoginVO;

public interface AuthService {
    LoginVO login(LoginDTO loginDTO);
}
