package com.lxj.MKF.module.post.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.IService;
import com.lxj.MKF.module.post.entity.po.Post;
import com.lxj.MKF.module.post.entity.vo.PostListVo;

import java.util.Map;

public interface IPostService extends IService<Post> {
    /**
     * 增加浏览量
     */
    boolean increaseViewCount(Long postId);

    /**
     * 点赞 / 取消点赞
     */
    Map<String, Object> toggleLike(Long postId, Long userId);

    /**
     * 查询当前用户是否点赞
     */
    Map<String, Object> getLikeStatus(Long postId, Long userId);
    /**
     * 增加评论数
     */
    boolean increaseCommentCount(Long postId);

    /**
     * 减少评论数
     */
    boolean decreaseCommentCount(Long postId);

    /**
     * 增加收藏数
     */
    boolean increaseCollectCount(Long postId);

    /**
     * 减少收藏数
     */
    boolean decreaseCollectCount(Long postId);

    Page<PostListVo> listPostWithLikeStatus(Long pageNum, Long pageSize, Long userId);
}
