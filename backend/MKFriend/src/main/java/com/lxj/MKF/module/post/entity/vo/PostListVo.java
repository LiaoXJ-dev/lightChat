package com.lxj.MKF.module.post.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostListVo {

    /**
     * 帖子主键ID
     */
    private Long id;

    /**
     * 发布者用户id
     */
    private Long userId;

    /**
     * 发布者名字
     */
    private String username;

    /**
     * 帖子标题
     */
    private String title;

    /**
     * 作者头像
     */
    private String avatar;

    /**
     * 图片/视频资源数组，存 url
     */
    private List<String> media;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 当前用户是否点赞
     */
    private Boolean liked;

    /**
     * 状态：0草稿，1正常，2审核中，3下架，4删除
     */
    private Integer status;

    /**
     * 是否置顶：0否，1是
     */
    private Integer isTop;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
