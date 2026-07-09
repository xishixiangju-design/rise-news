package com.rise.news.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rise.news.entity.News;

import java.util.List;

public interface NewsService extends IService<News> {
    List<News> getFocusNews(Long categoryId);
    List<News> getNewsList(Long categoryId, int page, int size);
    News getNewsDetail(Long id);
    void incrementViewCount(Long newsId);
    List<News> getRankingNews(int limit);
    boolean likeNews(Long newsId, Long userId);
    boolean getNewsLikeStatus(Long newsId, Long userId);
    com.baomidou.mybatisplus.extension.plugins.pagination.Page<News> searchNews(String keyword, int page, int size);
    List<String> getTrendingKeywords(int limit);

    boolean toggleCollection(Long newsId, Long userId);

    boolean getCollectionStatus(Long newsId, Long userId);

    List<News> getMyCollections(Long userId);

    List<News> getMyArticles(Long userId);
}
