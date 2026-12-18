package com.lxj.MKF.module.post.service;


import com.baomidou.mybatisplus.spring.service.IService;
import com.lxj.MKF.module.post.entity.dto.postcommenDto.PostCommentAddDTO;
import com.lxj.MKF.module.post.entity.dto.postcommenDto.PostCommentUpdateDTO;
import com.lxj.MKF.module.post.entity.po.PostComment;
import com.lxj.MKF.module.post.entity.vo.postCommenVo.PostCommentVO;

import java.util.List;

/**
 * 帖子评论 Service
 */
public interface PostCommentService extends IService<PostComment> {

    /**
     * 新增评论
     *
     * @param dto    评论参数
     * @param userId 当前登录用户ID
     * @return 评论ID
     */
    Long addComment(PostCommentAddDTO dto, Long userId);

    /**
     * 修改评论
     *
     * @param dto    修改参数
     * @param userId 当前登录用户ID
     */
    void updateComment(PostCommentUpdateDTO dto, Long userId);

    /**
     * 删除评论，逻辑删除
     *
     * @param id     评论ID
     * @param userId 当前登录用户ID
     */
    void deleteComment(Long id, Long userId);

    /**
     * 查询帖子评论列表
     *
     * @param postId 帖子ID
     * @return 评论列表
     */
    List<PostCommentVO> listComments(Long postId);
}
