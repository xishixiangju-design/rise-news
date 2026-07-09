package com.rise.news.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentVO {
    private Long id;
    private Long newsId;
    private Long userId;
    private String nickname;
    private String content;
    private Long parentId;
    private String parentNickname;
    private Integer likeCount;
    private Integer dislikeCount;
    private LocalDateTime createdAt;
    private List<CommentVO> replies;
}
