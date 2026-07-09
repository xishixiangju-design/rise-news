package com.rise.news.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rise.news.common.Result;
import com.rise.news.entity.NotificationVO;
import com.rise.news.service.NotificationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final com.rise.news.common.JwtUtils jwtUtils;

    public NotificationController(NotificationService notificationService, com.rise.news.common.JwtUtils jwtUtils) {
        this.notificationService = notificationService;
        this.jwtUtils = jwtUtils;
    }

    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount(jakarta.servlet.http.HttpServletRequest request) {
        Long userId = extractUserId(request);
        if (userId == null) {
            return Result.success(0L);
        }
        long count = notificationService.getUnreadCount(userId);
        return Result.success(count);
    }

    @GetMapping("/list")
    public Result<Page<NotificationVO>> getNotificationList(
            jakarta.servlet.http.HttpServletRequest request,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = extractUserId(request);
        if (userId == null) {
            throw new com.rise.news.common.BizException(401, "请先登录");
        }
        Page<NotificationVO> list = notificationService.getNotificationList(userId, page, size);
        return Result.success(list);
    }

    @PutMapping("/read/{id}")
    public Result<Boolean> markAsRead(jakarta.servlet.http.HttpServletRequest request, @PathVariable Long id) {
        Long userId = extractUserId(request);
        if (userId == null) {
            throw new com.rise.news.common.BizException(401, "请先登录");
        }
        boolean status = notificationService.markAsRead(id, userId);
        return Result.success(status);
    }

    @PutMapping("/read-all")
    public Result<Boolean> markAllAsRead(jakarta.servlet.http.HttpServletRequest request) {
        Long userId = extractUserId(request);
        if (userId == null) {
            throw new com.rise.news.common.BizException(401, "请先登录");
        }
        boolean status = notificationService.markAllAsRead(userId);
        return Result.success(status);
    }

    private Long extractUserId(jakarta.servlet.http.HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (org.springframework.util.StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            String token = bearerToken.substring(7);
            if (jwtUtils.validateToken(token)) {
                io.jsonwebtoken.Claims claims = jwtUtils.parseToken(token);
                return Long.parseLong(claims.getSubject());
            }
        }
        return null;
    }
}
