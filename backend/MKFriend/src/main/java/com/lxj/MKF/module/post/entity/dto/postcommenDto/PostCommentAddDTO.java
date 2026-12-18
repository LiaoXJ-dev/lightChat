package com.lxj.MKF.module.post.entity.dto.postcommenDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增评论请求参数
 */
@Data
public class PostCommentAddDTO {

    /**
     * 帖子ID
     */
    @NotNull(message = "帖子ID不能为空")
    private Long postId;

    /**
     * 评论内容
     */
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论内容不能超过1000字")
    private String content;

    /**
     * 父评论ID，一级评论传0或不传
     */
    private Long parentId = 0L;

    /**
     * 被回复用户ID
     */
    private Long replyUserId;
}
