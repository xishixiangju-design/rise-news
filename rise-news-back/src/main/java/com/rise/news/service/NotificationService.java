package com.rise.news.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.rise.news.entity.Notification;
import com.rise.news.entity.NotificationVO;

public interface NotificationService extends IService<Notification> {
    void createNotification(Long userId, Long senderId, String type, Long sourceId, String content);
    long getUnreadCount(Long userId);
    Page<NotificationVO> getNotificationList(Long userId, int page, int size);
    boolean markAsRead(Long id, Long userId);
    boolean markAllAsRead(Long userId);
}
