package com.rise.news.controller;

import com.rise.news.common.BizException;
import com.rise.news.common.ErrorCode;
import com.rise.news.common.JwtUtils;
import com.rise.news.common.Result;
import com.rise.news.entity.User;
import com.rise.news.mapper.UserMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final JwtUtils jwtUtils;
    private final UserMapper userMapper;

    @GetMapping("/me")
    public Result<User> getMe(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (!StringUtils.hasText(bearerToken) || !bearerToken.startsWith("Bearer ")) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        String token = bearerToken.substring(7);
        if (!jwtUtils.validateToken(token)) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        
        Claims claims = jwtUtils.parseToken(token);
        Long userId = Long.parseLong(claims.getSubject());
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        
        // 脱敏，不返回密码
        user.setPasswordHash(null);
        
        return Result.success(user);
    }

    @org.springframework.web.bind.annotation.PostMapping("/upgrade")
    public Result<Boolean> upgradeToVip(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (!StringUtils.hasText(bearerToken) || !bearerToken.startsWith("Bearer ")) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        String token = bearerToken.substring(7);
        if (!jwtUtils.validateToken(token)) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        
        Claims claims = jwtUtils.parseToken(token);
        Long userId = Long.parseLong(claims.getSubject());
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        
        user.setIsPaid(1);
        int updated = userMapper.updateById(user);
        return Result.success(updated > 0);
    }
}
