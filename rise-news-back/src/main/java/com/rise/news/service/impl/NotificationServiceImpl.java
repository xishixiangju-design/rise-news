package com.rise.news.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rise.news.entity.Notification;
import com.rise.news.entity.NotificationVO;
import com.rise.news.entity.User;
import com.rise.news.mapper.NotificationMapper;
import com.rise.news.mapper.UserMapper;
import com.rise.news.service.NotificationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {

    private final UserMapper userMapper;

    public NotificationServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public void createNotification(Long userId, Long senderId, String type, Long sourceId, String content) {
        if (userId.equals(senderId)) {
            return; // Don't notify self
        }
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setSenderId(senderId);
        notification.setType(type);
        notification.setSourceId(sourceId);
        notification.setContent(content);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setUpdatedAt(LocalDateTime.now());
        this.save(notification);
    }

    @Override
    public long getUnreadCount(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
               .eq(Notification::getIsRead, false);
        return this.count(wrapper);
    }

    @Override
    public Page<NotificationVO> getNotificationList(Long userId, int page, int size) {
        Page<Notification> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
               .orderByDesc(Notification::getCreatedAt);
        Page<Notification> notificationPage = this.page(pageParam, wrapper);

        Page<NotificationVO> voPage = new Page<>(pageParam.getCurrent(), pageParam.getSize(), pageParam.getTotal());
        List<NotificationVO> voList = new ArrayList<>();

        for (Notification notif : notificationPage.getRecords()) {
            NotificationVO vo = new NotificationVO();
            vo.setId(notif.getId());
            vo.setUserId(notif.getUserId());
            vo.setSenderId(notif.getSenderId());
            vo.setType(notif.getType());
            vo.setSourceId(notif.getSourceId());
            vo.setContent(notif.getContent());
            vo.setIsRead(notif.getIsRead());
            vo.setCreatedAt(notif.getCreatedAt());

            User sender = userMapper.selectById(notif.getSenderId());
            if (sender != null) {
                vo.setSenderName(sender.getNickname() != null ? sender.getNickname() : sender.getEmail());
            } else {
                vo.setSenderName("Unknown User");
            }
            voList.add(vo);
        }
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public boolean markAsRead(Long id, Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getId, id)
               .eq(Notification::getUserId, userId);
        Notification notification = this.getOne(wrapper);
        if (notification != null) {
            notification.setIsRead(true);
            notification.setUpdatedAt(LocalDateTime.now());
            return this.updateById(notification);
        }
        return false;
    }

    @Override
    public boolean markAllAsRead(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
               .eq(Notification::getIsRead, false);
        
        Notification updateNotif = new Notification();
        updateNotif.setIsRead(true);
        updateNotif.setUpdatedAt(LocalDateTime.now());
        
        return this.update(updateNotif, wrapper);
    }
}
