package com.rise.news.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rise.news.common.BizException;
import com.rise.news.common.JwtUtils;
import com.rise.news.dto.LoginDTO;
import com.rise.news.dto.RegisterDTO;
import com.rise.news.entity.User;
import com.rise.news.mapper.UserMapper;
import com.rise.news.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Override
    public String login(LoginDTO loginDTO) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getEmail, loginDTO.getEmail()));

        if (user == null || !passwordEncoder.matches(loginDTO.getPassword(), user.getPasswordHash())) {
            throw new BizException(400, "Invalid email or password");
        }

        return jwtUtils.generateToken(user.getId(), user.getEmail());
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getEmail, registerDTO.getEmail()));
        if (count > 0) {
            throw new BizException(400, "Email already exists");
        }

        User user = new User();
        user.setEmail(registerDTO.getEmail());
        user.setPasswordHash(passwordEncoder.encode(registerDTO.getPassword()));
        user.setNickname(registerDTO.getNickname());
        user.setIsPaid(0);
        user.setRole("USER");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.insert(user);
    }
}
