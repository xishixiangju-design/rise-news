package com.rise.news.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rise.news.entity.News;
import com.rise.news.entity.User;
import com.rise.news.entity.Collection;
import com.rise.news.mapper.CollectionMapper;
import com.rise.news.mapper.NewsMapper;
import com.rise.news.mapper.UserMapper;
import com.rise.news.service.NewsService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.rise.news.entity.NewsDoc;
import com.rise.news.repository.NewsEsRepository;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.domain.PageRequest;

@Slf4j
@Service
public class NewsServiceImpl extends ServiceImpl<NewsMapper, News> implements NewsService {

    private final StringRedisTemplate stringRedisTemplate;
    private final UserMapper userMapper;
    private final com.rise.news.service.NotificationService notificationService;
    private static final String NEWS_RANKING_KEY = "news:ranking:views";
    private static final String SEARCH_KEYWORDS_KEY = "search:keywords:ranking";

    private final CollectionMapper collectionMapper;
    private final NewsEsRepository newsEsRepository;
    private final ElasticsearchOperations elasticsearchOperations;

    public NewsServiceImpl(StringRedisTemplate stringRedisTemplate, UserMapper userMapper, com.rise.news.service.NotificationService notificationService, CollectionMapper collectionMapper, NewsEsRepository newsEsRepository, ElasticsearchOperations elasticsearchOperations) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.userMapper = userMapper;
        this.notificationService = notificationService;
        this.collectionMapper = collectionMapper;
        this.newsEsRepository = newsEsRepository;
        this.elasticsearchOperations = elasticsearchOperations;
    }

    @Override
    public List<News> getFocusNews(Long categoryId) {
        // Assume focus news are the latest 5 published news
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(News::getStatus, "PUBLISHED");
        if (categoryId != null) {
            wrapper.eq(News::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(News::getCreatedAt)
               .last("LIMIT 5");
        return this.list(wrapper);
    }

    @Override
    public List<News> getNewsList(Long categoryId, int page, int size) {
        Page<News> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(News::getStatus, "PUBLISHED");
        if (categoryId != null) {
            wrapper.eq(News::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(News::getCreatedAt);
        return this.page(pageParam, wrapper).getRecords();
    }

    @Override
    public News getNewsDetail(Long id) {
        News news = this.getById(id);
        if (news != null && news.getAuthorId() != null) {
            User user = userMapper.selectById(news.getAuthorId());
            if (user != null) {
                news.setAuthorName(user.getNickname() != null ? user.getNickname() : user.getEmail());
            }
        }
        return news;
    }

    @org.springframework.scheduling.annotation.Async
    @Override
    public void incrementViewCount(Long newsId) {
        try {
            // Increment the view count in Redis ZSet
            stringRedisTemplate.opsForZSet().incrementScore(NEWS_RANKING_KEY, String.valueOf(newsId), 1);
        } catch (Exception e) {
            log.error("Failed to increment view count in Redis for newsId: " + newsId, e);
        }
        
        // Note: In a real system, you would have a scheduled task to sync this to MySQL periodically.
        // For now, let's also update MySQL directly or just rely on Redis for the ranking.
        // To ensure consistency, we can update MySQL as well.
        News news = this.getById(newsId);
        if (news != null) {
            news.setViewCount((news.getViewCount() == null ? 0 : news.getViewCount()) + 1);
            this.updateById(news);
        }
    }

    @Override
    public List<News> getRankingNews(int limit) {
        Set<String> topNewsIds = null;
        try {
            // Get top 'limit' news IDs from Redis ZSet
            topNewsIds = stringRedisTemplate.opsForZSet().reverseRange(NEWS_RANKING_KEY, 0, limit - 1);
        } catch (Exception e) {
            log.error("Failed to get ranking news from Redis", e);
        }
        
        if (topNewsIds == null || topNewsIds.isEmpty()) {
            // Fallback: get top viewed news from database
            LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(News::getStatus, "PUBLISHED")
                   .orderByDesc(News::getViewCount)
                   .last("LIMIT " + limit);
            return this.list(wrapper);
        }
        
        // Fetch news details from database based on the IDs
        List<Long> ids = topNewsIds.stream().map(Long::parseLong).collect(Collectors.toList());
        List<News> newsList = this.listByIds(ids);
        
        // Order the results to match the ZSet order
        List<News> orderedList = new ArrayList<>();
        for (Long id : ids) {
            newsList.stream().filter(n -> n.getId().equals(id)).findFirst().ifPresent(orderedList::add);
        }
        
        return orderedList;
    }

    @Override
    public boolean likeNews(Long newsId, Long userId) {
        String key = "news:liked_users:" + newsId;
        Boolean isMember = stringRedisTemplate.opsForSet().isMember(key, String.valueOf(userId));
        if (Boolean.TRUE.equals(isMember)) {
            // Unlike
            stringRedisTemplate.opsForSet().remove(key, String.valueOf(userId));
            News news = this.getById(newsId);
            if (news != null && news.getLikeCount() != null && news.getLikeCount() > 0) {
                news.setLikeCount(news.getLikeCount() - 1);
                this.updateById(news);
            }
            return false;
        } else {
            // Like
            stringRedisTemplate.opsForSet().add(key, String.valueOf(userId));
            News news = this.getById(newsId);
            if (news != null) {
                news.setLikeCount((news.getLikeCount() == null ? 0 : news.getLikeCount()) + 1);
                this.updateById(news);
                notificationService.createNotification(news.getAuthorId(), userId, "LIKE_NEWS", news.getId(), null);
            }
            return true;
        }
    }

    @Override
    public boolean getNewsLikeStatus(Long newsId, Long userId) {
        String key = "news:liked_users:" + newsId;
        Boolean isMember = stringRedisTemplate.opsForSet().isMember(key, String.valueOf(userId));
        return Boolean.TRUE.equals(isMember);
    }

    @Override
    public Page<News> searchNews(String keyword, int page, int size) {
        if (org.springframework.util.StringUtils.hasText(keyword)) {
            try {
                // Increment keyword search count in Redis ZSet
                stringRedisTemplate.opsForZSet().incrementScore(SEARCH_KEYWORDS_KEY, keyword.trim(), 1);
            } catch (Exception e) {
                log.error("Failed to increment search keyword count in Redis for keyword: " + keyword, e);
            }
        }

        Page<News> pageParam = new Page<>(page, size);
        
        try {
            Criteria criteria = new Criteria("status").is("PUBLISHED");
            if (org.springframework.util.StringUtils.hasText(keyword)) {
                Criteria searchCriteria = new Criteria("title").matches(keyword).or("content").matches(keyword);
                criteria.subCriteria(searchCriteria);
            }
            Query query = new CriteriaQuery(criteria);
            query.setPageable(PageRequest.of(page - 1, size)); // ES page is 0-indexed
            
            SearchHits<NewsDoc> searchHits = elasticsearchOperations.search(query, NewsDoc.class);
            List<News> records = searchHits.getSearchHits().stream().map(hit -> {
                NewsDoc doc = hit.getContent();
                News news = new News();
                news.setId(doc.getNewsId());
                news.setTitle(doc.getTitle());
                news.setSummary(doc.getSummary());
                news.setContent(doc.getContent());
                news.setCategoryId(doc.getCategoryId());
                news.setAuthorId(doc.getAuthorId());
                news.setStatus(doc.getStatus());
                news.setCreatedAt(doc.getCreatedAt());
                return news;
            }).collect(Collectors.toList());
            
            pageParam.setRecords(records);
            pageParam.setTotal(searchHits.getTotalHits());
            return pageParam;
            
        } catch (Exception e) {
            log.error("Elasticsearch failed, falling back to MySQL LIKE", e);
            LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(News::getStatus, "PUBLISHED");
            if (org.springframework.util.StringUtils.hasText(keyword)) {
                wrapper.and(w -> w.like(News::getTitle, keyword).or().like(News::getContent, keyword));
            }
            wrapper.orderByDesc(News::getCreatedAt);
            return this.page(pageParam, wrapper);
        }
    }

    @Override
    public List<String> getTrendingKeywords(int limit) {
        Set<String> topKeywords = null;
        try {
            topKeywords = stringRedisTemplate.opsForZSet().reverseRange(SEARCH_KEYWORDS_KEY, 0, limit - 1);
        } catch (Exception e) {
            log.error("Failed to get trending keywords from Redis", e);
        }
        if (topKeywords == null || topKeywords.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(topKeywords);
    }

    @Override
    public boolean toggleCollection(Long newsId, Long userId) {
        LambdaQueryWrapper<Collection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collection::getNewsId, newsId).eq(Collection::getUserId, userId);
        Collection existing = collectionMapper.selectOne(wrapper);
        
        if (existing != null) {
            collectionMapper.deleteById(existing.getId());
            return false;
        } else {
            Collection collection = new Collection();
            collection.setNewsId(newsId);
            collection.setUserId(userId);
            collection.setCreatedAt(java.time.LocalDateTime.now());
            collectionMapper.insert(collection);
            return true;
        }
    }

    @Override
    public boolean getCollectionStatus(Long newsId, Long userId) {
        LambdaQueryWrapper<Collection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collection::getNewsId, newsId).eq(Collection::getUserId, userId);
        return collectionMapper.selectCount(wrapper) > 0;
    }

    @Override
    public List<News> getMyCollections(Long userId) {
        LambdaQueryWrapper<Collection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collection::getUserId, userId).orderByDesc(Collection::getCreatedAt);
        List<Collection> collections = collectionMapper.selectList(wrapper);
        
        if (collections.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Long> newsIds = collections.stream().map(Collection::getNewsId).collect(Collectors.toList());
        List<News> newsList = this.listByIds(newsIds);
        
        // Preserve order
        List<News> orderedList = new ArrayList<>();
        for (Long id : newsIds) {
            newsList.stream().filter(n -> n.getId().equals(id)).findFirst().ifPresent(orderedList::add);
        }
        
        return orderedList;
    }

    @Override
    public List<News> getMyArticles(Long userId) {
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(News::getAuthorId, userId).orderByDesc(News::getCreatedAt);
        return this.list(wrapper);
    }

    @Override
    public boolean save(News entity) {
        boolean saved = super.save(entity);
        if (saved) {
            syncToEs(entity);
        }
        return saved;
    }

    @Override
    public boolean updateById(News entity) {
        boolean updated = super.updateById(entity);
        if (updated) {
            syncToEs(this.getById(entity.getId()));
        }
        return updated;
    }

    @Override
    public boolean removeById(java.io.Serializable id) {
        boolean removed = super.removeById(id);
        if (removed) {
            newsEsRepository.deleteById(String.valueOf(id));
        }
        return removed;
    }

    private void syncToEs(News news) {
        try {
            NewsDoc doc = new NewsDoc();
            doc.setId(String.valueOf(news.getId()));
            doc.setNewsId(news.getId());
            doc.setTitle(news.getTitle());
            doc.setSummary(news.getSummary());
            doc.setContent(news.getContent());
            doc.setCategoryId(news.getCategoryId());
            doc.setAuthorId(news.getAuthorId());
            doc.setStatus(news.getStatus());
            doc.setCreatedAt(news.getCreatedAt());
            newsEsRepository.save(doc);
        } catch (Exception e) {
            log.error("Failed to sync news to ES, newsId: " + news.getId(), e);
        }
    }
}
