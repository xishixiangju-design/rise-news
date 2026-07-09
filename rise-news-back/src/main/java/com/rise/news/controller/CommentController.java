package com.rise.news.controller;

import com.rise.news.common.Result;
import com.rise.news.entity.Comment;
import com.rise.news.entity.CommentDTO;
import com.rise.news.service.CommentService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;
    private final com.rise.news.common.JwtUtils jwtUtils;
    private final com.rise.news.service.NotificationService notificationService;

    public CommentController(CommentService commentService, com.rise.news.common.JwtUtils jwtUtils, com.rise.news.service.NotificationService notificationService) {
        this.commentService = commentService;
        this.jwtUtils = jwtUtils;
        this.notificationService = notificationService;
    }

    @GetMapping("/list")
    public Result<List<com.rise.news.entity.CommentVO>> getList(@RequestParam Long newsId) {
        List<com.rise.news.entity.CommentVO> list = commentService.getCommentTreeByNewsId(newsId);
        return Result.success(list);
    }

    @PostMapping("/publish")
    public Result<Comment> publish(jakarta.servlet.http.HttpServletRequest request, @RequestBody Comment comment) {
        Long userId = extractUserId(request);
        if (userId != null) {
            comment.setUserId(userId);
        } else if (comment.getUserId() == null) {
            comment.setUserId(1L); // Fallback dummy user
        }
        comment.setLikeCount(0);
        comment.setDislikeCount(0);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUpdatedAt(LocalDateTime.now());
        commentService.save(comment);
        
        if (comment.getParentId() != null) {
            Comment parent = commentService.getById(comment.getParentId());
            if (parent != null) {
                notificationService.createNotification(parent.getUserId(), comment.getUserId(), "REPLY_COMMENT", comment.getId(), comment.getContent());
            }
        }
        
        return Result.success(comment);
    }

    @PostMapping("/{id}/like")
    public Result<Boolean> likeComment(jakarta.servlet.http.HttpServletRequest request, @PathVariable Long id) {
        Long userId = extractUserId(request);
        if (userId == null) {
            throw new com.rise.news.common.BizException(401, "请先登录");
        }
        boolean status = commentService.likeComment(id, userId);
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
