package com.rise.news.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rise.news.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
