package com.lxj.MKF.module.post.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName(value = "post", autoResultMap = true)
public class Post {

    /**
     * 帖子主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 发布者用户id，关联user表id
     */
    private Long userId;

    private String username;
    /**
     * 圈子id，为空代表公开广场帖子
     */
    private Long circleId;

    /**
     * 帖子标题
     */
    private String title;
    /**
     * 作者头像
     */
    private String avatar;

    /**
     * 帖子正文内容
     */
    private String content;

    /**
     * 图片/视频资源数组，存url
     */
    @com.baomidou.mybatisplus.annotation.TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> media;

    /**
     * 浏览量
     */
    private Integer viewCount;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 评论数
     */
    private Integer commentCount;

    /**
     * 收藏数
     */
    private Integer collectCount;

    /**
     * 状态：0草稿，1正常，2审核中，3下架，4删除
     */
    private Integer status;

    /**
     * 是否置顶 0否1是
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
