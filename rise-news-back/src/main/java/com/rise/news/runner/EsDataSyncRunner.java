package com.rise.news.runner;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rise.news.entity.News;
import com.rise.news.entity.NewsDoc;
import com.rise.news.mapper.NewsMapper;
import com.rise.news.repository.NewsEsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class EsDataSyncRunner implements ApplicationRunner {

    private final NewsMapper newsMapper;
    private final NewsEsRepository newsEsRepository;

    public EsDataSyncRunner(NewsMapper newsMapper, NewsEsRepository newsEsRepository) {
        this.newsMapper = newsMapper;
        this.newsEsRepository = newsEsRepository;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            long esCount = newsEsRepository.count();
            if (esCount == 0) {
                log.info("Elasticsearch index is empty. Starting full data sync from MySQL...");
                LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
                List<News> newsList = newsMapper.selectList(wrapper);
                
                if (newsList != null && !newsList.isEmpty()) {
                    List<NewsDoc> docs = newsList.stream().map(news -> {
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
                        return doc;
                    }).collect(Collectors.toList());
                    
                    newsEsRepository.saveAll(docs);
                    log.info("Successfully synced {} news articles to Elasticsearch.", docs.size());
                } else {
                    log.info("No news data found in MySQL to sync.");
                }
            } else {
                log.info("Elasticsearch already contains data ({} records). Skipping sync.", esCount);
            }
        } catch (Exception e) {
            log.error("Failed to sync data to Elasticsearch during startup.", e);
        }
    }
}
