package com.rise.news.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rise.news.entity.News;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NewsMapper extends BaseMapper<News> {
}
