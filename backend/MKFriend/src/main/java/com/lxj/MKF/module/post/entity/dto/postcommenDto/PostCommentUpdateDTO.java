package com.lxj.MKF.module.post.entity.dto.postcommenDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改评论请求参数
 */
@Data
public class PostCommentUpdateDTO {

    /**
     * 评论ID
     */
    @NotNull(message = "评论ID不能为空")
    private Long id;

    /**
     * 评论内容
     */
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论内容不能超过1000字")
    private String content;
}
