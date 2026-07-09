package com.rise.news.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rise.news.entity.Comment;
import com.rise.news.entity.CommentDTO;
import com.rise.news.entity.User;
import com.rise.news.entity.CommentVO;
import com.rise.news.mapper.CommentMapper;
import com.rise.news.mapper.UserMapper;
import com.rise.news.service.CommentService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final UserMapper userMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final com.rise.news.service.NotificationService notificationService;

    public CommentServiceImpl(UserMapper userMapper, StringRedisTemplate stringRedisTemplate, com.rise.news.service.NotificationService notificationService) {
        this.userMapper = userMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.notificationService = notificationService;
    }

    @Override
    public List<CommentDTO> getCommentsByNewsId(Long newsId, int limit) {
        QueryWrapper<Comment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("news_id", newsId).orderByDesc("created_at").last("LIMIT " + limit);
        List<Comment> comments = this.list(queryWrapper);

        List<CommentDTO> dtos = new ArrayList<>();
        for (Comment comment : comments) {
            CommentDTO dto = new CommentDTO();
            dto.setId(comment.getId());
            dto.setNewsId(comment.getNewsId());
            dto.setUserId(comment.getUserId());
            dto.setContent(comment.getContent());
            dto.setParentId(comment.getParentId());
            dto.setLikeCount(comment.getLikeCount());
            dto.setDislikeCount(comment.getDislikeCount());
            dto.setCreatedAt(comment.getCreatedAt());

            User user = userMapper.selectById(comment.getUserId());
            if (user != null) {
                dto.setNickname(user.getNickname());
            }

            if (comment.getParentId() != null) {
                Comment parent = this.getById(comment.getParentId());
                if (parent != null) {
                    dto.setParentContent(parent.getContent());
                    User parentUser = userMapper.selectById(parent.getUserId());
                    if (parentUser != null) {
                        dto.setParentNickname(parentUser.getNickname());
                    }
                }
            }
            dtos.add(dto);
        }
        return dtos;
    }

    @Override
    public List<CommentVO> getCommentTreeByNewsId(Long newsId) {
        QueryWrapper<Comment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("news_id", newsId).orderByAsc("created_at");
        List<Comment> allComments = this.list(queryWrapper);

        List<CommentVO> rootComments = new ArrayList<>();
        java.util.Map<Long, List<CommentVO>> repliesMap = new java.util.HashMap<>();

        List<CommentVO> allVOs = new ArrayList<>();
        for (Comment comment : allComments) {
            CommentVO vo = new CommentVO();
            vo.setId(comment.getId());
            vo.setNewsId(comment.getNewsId());
            vo.setUserId(comment.getUserId());
            vo.setContent(comment.getContent());
            vo.setParentId(comment.getParentId());
            vo.setLikeCount(comment.getLikeCount());
            vo.setDislikeCount(comment.getDislikeCount());
            vo.setCreatedAt(comment.getCreatedAt());

            User user = userMapper.selectById(comment.getUserId());
            if (user != null) {
                vo.setNickname(user.getNickname());
            } else {
                vo.setNickname("Unknown User");
            }

            allVOs.add(vo);
        }

        for (CommentVO vo : allVOs) {
            if (vo.getParentId() == null) {
                vo.setReplies(new ArrayList<>());
                rootComments.add(vo);
            } else {
                Long directParentId = vo.getParentId();
                CommentVO directParent = allVOs.stream().filter(v -> v.getId().equals(directParentId)).findFirst().orElse(null);
                if (directParent != null) {
                    vo.setParentNickname(directParent.getNickname());
                }

                Long rootId = findRootParentId(directParentId, allComments);
                if (rootId != null) {
                    repliesMap.computeIfAbsent(rootId, k -> new ArrayList<>()).add(vo);
                }
            }
        }

        for (CommentVO root : rootComments) {
            List<CommentVO> reps = repliesMap.getOrDefault(root.getId(), new ArrayList<>());
            root.setReplies(reps);
        }

        rootComments.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));

        return rootComments;
    }

    private Long findRootParentId(Long parentId, List<Comment> allComments) {
        Long currentId = parentId;
        while (currentId != null) {
            Long finalCurrentId = currentId;
            Comment parent = allComments.stream().filter(c -> c.getId().equals(finalCurrentId)).findFirst().orElse(null);
            if (parent != null) {
                if (parent.getParentId() == null) {
                    return parent.getId();
                } else {
                    currentId = parent.getParentId();
                }
            } else {
                break;
            }
        }
        return currentId;
    }

    @Override
    public boolean likeComment(Long commentId, Long userId) {
        String key = "comment:liked_users:" + commentId;
        Boolean isMember = stringRedisTemplate.opsForSet().isMember(key, String.valueOf(userId));
        if (Boolean.TRUE.equals(isMember)) {
            // Unlike
            stringRedisTemplate.opsForSet().remove(key, String.valueOf(userId));
            Comment comment = this.getById(commentId);
            if (comment != null && comment.getLikeCount() != null && comment.getLikeCount() > 0) {
                comment.setLikeCount(comment.getLikeCount() - 1);
                this.updateById(comment);
            }
            return false;
        } else {
            // Like
            stringRedisTemplate.opsForSet().add(key, String.valueOf(userId));
            Comment comment = this.getById(commentId);
            if (comment != null) {
                comment.setLikeCount((comment.getLikeCount() == null ? 0 : comment.getLikeCount()) + 1);
                this.updateById(comment);
                notificationService.createNotification(comment.getUserId(), userId, "LIKE_COMMENT", comment.getId(), null);
            }
            return true;
        }
    }
}
