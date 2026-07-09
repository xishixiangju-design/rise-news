package com.rise.news.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommentDTO {
    private Long id;
    private Long newsId;
    private Long userId;
    private String nickname;
    private String content;
    private Long parentId;
    private String parentNickname;
    private String parentContent;
    private Integer likeCount;
    private Integer dislikeCount;
    private LocalDateTime createdAt;
}
