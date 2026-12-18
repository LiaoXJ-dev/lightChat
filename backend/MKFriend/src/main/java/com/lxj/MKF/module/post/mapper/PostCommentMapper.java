package com.lxj.MKF.module.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lxj.MKF.module.post.entity.po.PostComment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 帖子评论 Mapper
 */
@Mapper
public interface PostCommentMapper extends BaseMapper<PostComment> {
}
