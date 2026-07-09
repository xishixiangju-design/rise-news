package com.rise.news.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rise.news.entity.Collection;
import com.rise.news.mapper.CollectionMapper;
import com.rise.news.service.CollectionService;
import org.springframework.stereotype.Service;

@Service
public class CollectionServiceImpl extends ServiceImpl<CollectionMapper, Collection> implements CollectionService {
}
