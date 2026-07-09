package com.rise.news.controller;

import com.rise.news.common.Result;
import com.rise.news.entity.News;
import com.rise.news.service.NewsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsService newsService;
    private final com.rise.news.common.JwtUtils jwtUtils;
    private final com.rise.news.mapper.UserMapper userMapper;

    public NewsController(NewsService newsService, com.rise.news.common.JwtUtils jwtUtils, com.rise.news.mapper.UserMapper userMapper) {
        this.newsService = newsService;
        this.jwtUtils = jwtUtils;
        this.userMapper = userMapper;
    }

    @GetMapping("/focus")
    public Result<List<News>> getFocusNews(@RequestParam(required = false) Long categoryId) {
        List<News> focusNews = newsService.getFocusNews(categoryId);
        return Result.success(focusNews);
    }

    @GetMapping("/list")
    public Result<List<News>> getNewsList(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<News> newsList = newsService.getNewsList(categoryId, page, size);
        return Result.success(newsList);
    }

    @GetMapping("/ranking")
    public Result<List<News>> getRankingNews(@RequestParam(defaultValue = "10") int limit) {
        List<News> rankingNews = newsService.getRankingNews(limit);
        return Result.success(rankingNews);
    }

    @GetMapping("/{id}")
    public Result<News> getNewsDetail(jakarta.servlet.http.HttpServletRequest request, @PathVariable Long id) {
        News news = newsService.getNewsDetail(id);
        if (news != null) {
            // Increment view count in Redis (and MySQL asynchronously or synchronously depending on the impl)
            newsService.incrementViewCount(id);
            // After incrementing, we might want to return the updated view count, but the entity fetched above 
            // still has the old view count unless we increment it here for display.
            news.setViewCount(news.getViewCount() + 1);

            // Paywall logic
            if (news.getIsPremium() != null && news.getIsPremium() == 1) {
                Long userId = extractUserId(request);
                boolean hasAccess = false;
                if (userId != null) {
                    com.rise.news.entity.User user = userMapper.selectById(userId);
                    if (user != null && user.getIsPaid() != null && user.getIsPaid() == 1) {
                        hasAccess = true;
                    }
                }
                
                if (!hasAccess) {
                    news.setPremiumAccessDenied(true);
                    if (news.getContent() != null && news.getContent().length() > 100) {
                        news.setContent(news.getContent().substring(0, 100) + "...\n\n[此为付费文章，请升级订阅以阅读完整内容]");
                    }
                }
            }
        }
        return Result.success(news);
    }

    @GetMapping("/search")
    public Result<com.baomidou.mybatisplus.extension.plugins.pagination.Page<News>> searchNews(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(newsService.searchNews(keyword, page, size));
    }

    @GetMapping("/search/trending")
    public Result<List<String>> getTrendingKeywords(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(newsService.getTrendingKeywords(limit));
    }

    // --- Admin APIs ---

    @GetMapping("/admin/list")
    public Result<com.baomidou.mybatisplus.extension.plugins.pagination.Page<News>> getAdminNewsList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<News> pageParam = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<News> wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.orderByDesc(News::getCreatedAt);
        return Result.success(newsService.page(pageParam, wrapper));
    }

    @PostMapping
    public Result<Boolean> addNews(jakarta.servlet.http.HttpServletRequest request, @RequestBody News news) {
        // Extract token and get userId
        String bearerToken = request.getHeader("Authorization");
        if (org.springframework.util.StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            String token = bearerToken.substring(7);
            if (jwtUtils.validateToken(token)) {
                io.jsonwebtoken.Claims claims = jwtUtils.parseToken(token);
                news.setAuthorId(Long.parseLong(claims.getSubject()));
            }
        }
        
        if (news.getAuthorId() == null) {
            throw new com.rise.news.common.BizException(401, "未能获取到作者信息，请重新登录");
        }
        
        if (news.getStatus() == null) {
            news.setStatus("PUBLISHED"); // Auto-pass for Phase 1
        }
        if (news.getViewCount() == null) news.setViewCount(0L);
        return Result.success(newsService.save(news));
    }

    @PutMapping("/{id}")
    public Result<Boolean> updateNews(@PathVariable Long id, @RequestBody News news) {
        news.setId(id);
        return Result.success(newsService.updateById(news));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteNews(@PathVariable Long id) {
        return Result.success(newsService.removeById(id));
    }

    @PostMapping("/{id}/like")
    public Result<Boolean> likeNews(jakarta.servlet.http.HttpServletRequest request, @PathVariable Long id) {
        Long userId = extractUserId(request);
        if (userId == null) {
            throw new com.rise.news.common.BizException(401, "请先登录");
        }
        boolean status = newsService.likeNews(id, userId);
        return Result.success(status);
    }

    @GetMapping("/{id}/like-status")
    public Result<Boolean> getNewsLikeStatus(jakarta.servlet.http.HttpServletRequest request, @PathVariable Long id) {
        Long userId = extractUserId(request);
        if (userId == null) {
            return Result.success(false);
        }
        boolean status = newsService.getNewsLikeStatus(id, userId);
        return Result.success(status);
    }

    @PostMapping("/{id}/collect")
    public Result<Boolean> collectNews(jakarta.servlet.http.HttpServletRequest request, @PathVariable Long id) {
        Long userId = extractUserId(request);
        if (userId == null) {
            throw new com.rise.news.common.BizException(401, "请先登录");
        }
        boolean status = newsService.toggleCollection(id, userId);
        return Result.success(status);
    }

    @GetMapping("/{id}/collect-status")
    public Result<Boolean> getNewsCollectStatus(jakarta.servlet.http.HttpServletRequest request, @PathVariable Long id) {
        Long userId = extractUserId(request);
        if (userId == null) {
            return Result.success(false);
        }
        boolean status = newsService.getCollectionStatus(id, userId);
        return Result.success(status);
    }

    @GetMapping("/my-collections")
    public Result<List<News>> getMyCollections(jakarta.servlet.http.HttpServletRequest request) {
        Long userId = extractUserId(request);
        if (userId == null) {
            throw new com.rise.news.common.BizException(401, "请先登录");
        }
        return Result.success(newsService.getMyCollections(userId));
    }

    @GetMapping("/my-articles")
    public Result<List<News>> getMyArticles(jakarta.servlet.http.HttpServletRequest request) {
        Long userId = extractUserId(request);
        if (userId == null) {
            throw new com.rise.news.common.BizException(401, "请先登录");
        }
        return Result.success(newsService.getMyArticles(userId));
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
