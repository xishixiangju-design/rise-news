package com.rise.news.service;

import com.rise.news.dto.LoginDTO;
import com.rise.news.dto.RegisterDTO;

public interface AuthService {
    String login(LoginDTO loginDTO);
    void register(RegisterDTO registerDTO);
}
