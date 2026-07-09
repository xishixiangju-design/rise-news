package com.rise.news.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rise.news.entity.Category;
import com.rise.news.mapper.CategoryMapper;
import com.rise.news.service.CategoryService;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
}
