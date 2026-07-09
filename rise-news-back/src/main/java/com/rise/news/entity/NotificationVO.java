package com.rise.news.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificationVO {
    private Long id;
    private Long userId;
    private Long senderId;
    private String senderName;
    private String type; // LIKE_NEWS, LIKE_COMMENT, REPLY_COMMENT
    private Long sourceId;
    private String content;
    private Boolean isRead;
    private LocalDateTime createdAt;
}
