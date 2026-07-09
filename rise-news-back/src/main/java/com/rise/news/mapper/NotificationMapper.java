package com.rise.news.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rise.news.entity.Notification;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
}
