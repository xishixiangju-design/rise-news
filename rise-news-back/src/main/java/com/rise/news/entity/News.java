package com.rise.news.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("news")
public class News {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private Long categoryId;
    private String summary;
    private String content;
    private String coverImg;
    private Long authorId;
    private Long viewCount;
    private Long likeCount;
    private String status;
    private Integer isPremium;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private Boolean premiumAccessDenied;

    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String authorName;
}
