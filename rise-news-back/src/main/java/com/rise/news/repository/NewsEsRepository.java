package com.rise.news.repository;

import com.rise.news.entity.NewsDoc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NewsEsRepository extends ElasticsearchRepository<NewsDoc, String> {
    Page<NewsDoc> findByTitleContainingOrContentContainingAndStatus(String title, String content, String status, Pageable pageable);
    Page<NewsDoc> findByStatus(String status, Pageable pageable);
}
