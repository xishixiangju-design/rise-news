package com.rise.news.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rise.news.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
