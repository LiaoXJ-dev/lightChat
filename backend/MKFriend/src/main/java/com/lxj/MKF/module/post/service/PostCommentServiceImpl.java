package com.lxj.MKF.module.post.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.lxj.MKF.module.post.entity.dto.postcommenDto.PostCommentAddDTO;
import com.lxj.MKF.module.post.entity.dto.postcommenDto.PostCommentUpdateDTO;
import com.lxj.MKF.module.post.entity.po.PostComment;
import com.lxj.MKF.module.post.entity.vo.postCommenVo.PostCommentVO;
import com.lxj.MKF.module.post.mapper.PostCommentMapper;
import com.lxj.MKF.module.post.service.PostCommentService;
import com.lxj.MKF.module.user.entity.po.User;
import com.lxj.MKF.module.user.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 帖子评论 Service 实现
 */
@Service
public class PostCommentServiceImpl
        extends ServiceImpl<PostCommentMapper, PostComment>
        implements PostCommentService {

    @Autowired
    UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addComment(PostCommentAddDTO dto, Long userId) {
        PostComment comment = new PostComment();
        comment.setPostId(dto.getPostId());
        comment.setUserId(userId);
        comment.setParentId(dto.getParentId() == null ? 0L : dto.getParentId());
        comment.setReplyUserId(dto.getReplyUserId());
        comment.setContent(dto.getContent());
        comment.setLikeCount(0);
        comment.setStatus(1);

        baseMapper.insert(comment);

        // 如果需要同步帖子评论数，可以在这里更新 post 表
        // postMapper.update(null, new LambdaUpdateWrapper<Post>()
        //         .eq(Post::getId, dto.getPostId())
        //         .setSql("comment_count = comment_count + 1"));

        return comment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateComment(PostCommentUpdateDTO dto, Long userId) {
        PostComment comment = baseMapper.selectById(dto.getId());

        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("只能修改自己的评论");
        }

        if (comment.getStatus() == 0) {
            throw new RuntimeException("评论已删除");
        }

        comment.setContent(dto.getContent());
        baseMapper.updateById(comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long id, Long userId) {
        PostComment comment = baseMapper.selectById(id);

        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("只能删除自己的评论");
        }

        // 逻辑删除
        comment.setStatus(0);
        baseMapper.updateById(comment);

        // 如果需要同步帖子评论数，可以在这里更新 post 表
        // postMapper.update(null, new LambdaUpdateWrapper<Post>()
        //         .eq(Post::getId, comment.getPostId())
        //         .setSql("comment_count = GREATEST(comment_count - 1, 0)"));
    }

    @Override
    public List<PostCommentVO> listComments(Long postId) {
        if (postId == null) {
            throw new RuntimeException("帖子ID不能为空");
        }

        // 查询该帖子下所有正常评论
        LambdaQueryWrapper<PostComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostComment::getPostId, postId)
                .eq(PostComment::getStatus, 1)
                .orderByAsc(PostComment::getCreatedAt);

        List<PostComment> comments = baseMapper.selectList(wrapper);

        if (comments == null || comments.isEmpty()) {
            return Collections.emptyList();
        }

        // 收集所有需要查询的用户 ID：
        // 评论发布者 userId + 被回复者 replyUserId
        Set<Long> userIds = new HashSet<>();

        for (PostComment comment : comments) {
            if (comment.getUserId() != null) {
                userIds.add(comment.getUserId());
            }
            if (comment.getReplyUserId() != null) {
                userIds.add(comment.getReplyUserId());
            }
        }

        // 一次性批量查询用户信息，避免循环逐条查询
        Map<Long, User> userMap;

        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectByIds(userIds);

            userMap = users.stream()
                    .collect(Collectors.toMap(
                            User::getId,
                            user -> user,
                            (oldValue, newValue) -> oldValue
                    ));
        } else {
            userMap = Collections.emptyMap();
        }

        // 转成 VO，并填充用户信息
        List<PostCommentVO> voList = comments.stream()
                .map(comment -> {
                    PostCommentVO vo = new PostCommentVO();
                    BeanUtils.copyProperties(comment, vo);

                    // 填充评论人昵称和头像
                    User commentUser = userMap.get(comment.getUserId());
                    if (commentUser != null) {
                        vo.setUsername(commentUser.getUsername());
                        vo.setAvatar(commentUser.getImage());
                    } else {
                        // 用户不存在时的兜底显示
                        vo.setUsername("已注销用户");
                        vo.setAvatar("");
                    }

                    // 填充被回复人昵称
                    if (comment.getReplyUserId() != null) {
                        User replyUser = userMap.get(comment.getReplyUserId());
                        if (replyUser != null) {
                            vo.setReplyUsername(replyUser.getUsername());
                        }
                    }

                    return vo;
                })
                .collect(Collectors.toList());

        // 组装一级评论和子评论
        return buildCommentTree(voList);
    }

    /**
     * 组装评论树
     *
     * @param voList 评论列表
     * @return 一级评论列表
     */
    private List<PostCommentVO> buildCommentTree(List<PostCommentVO> voList) {
        // 按父评论ID分组
        Map<Long, List<PostCommentVO>> childrenMap = voList.stream()
                .filter(vo -> vo.getParentId() != null && vo.getParentId() != 0L)
                .collect(Collectors.groupingBy(PostCommentVO::getParentId));

        List<PostCommentVO> rootList = new ArrayList<>();

        for (PostCommentVO vo : voList) {
            if (vo.getParentId() == null || vo.getParentId() == 0L) {
                vo.setChildren(childrenMap.getOrDefault(vo.getId(), new ArrayList<>()));
                rootList.add(vo);
            }
        }

        return rootList;
    }
}
