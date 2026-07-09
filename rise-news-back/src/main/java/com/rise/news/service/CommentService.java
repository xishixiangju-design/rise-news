package com.rise.news.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rise.news.entity.Comment;
import com.rise.news.entity.CommentDTO;

import java.util.List;

public interface CommentService extends IService<Comment> {
    List<CommentDTO> getCommentsByNewsId(Long newsId, int limit);
    List<com.rise.news.entity.CommentVO> getCommentTreeByNewsId(Long newsId);
    boolean likeComment(Long commentId, Long userId);
}
