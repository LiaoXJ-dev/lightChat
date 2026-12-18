package com.lxj.MKF.module.post.entity.vo.postCommenVo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论列表展示对象
 */
@Data
public class PostCommentVO {

    /**
     * 评论ID
     */
    private Long id;

    /**
     * 帖子ID
     */
    private Long postId;

    /**
     * 评论用户ID
     */
    private Long userId;

    /**
     * 父评论ID
     */
    private Long parentId;

    /**
     * 被回复用户ID
     */
    private Long replyUserId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 评论点赞数
     */
    private Integer likeCount;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 评论人昵称
     */
    private String username;

    /**
     * 评论人头像
     */
    private String avatar;

    /**
     * 被回复人昵称
     */
    private String replyUsername;

    /**
     * 子评论列表
     */
    private List<PostCommentVO> children;
}
