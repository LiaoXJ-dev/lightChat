package com.lxj.MKF.module.post.controller;


import com.lxj.MKF.module.post.entity.dto.postcommenDto.PostCommentAddDTO;
import com.lxj.MKF.module.post.entity.dto.postcommenDto.PostCommentUpdateDTO;
import com.lxj.MKF.module.post.entity.vo.postCommenVo.PostCommentVO;
import com.lxj.MKF.module.post.service.PostCommentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 帖子评论 Controller
 */
@RestController
@RequestMapping("/post/comment")
public class PostCommentController {

    @Autowired
    private PostCommentService postCommentService;

    /**
     * 新增评论
     */
    @PostMapping
    public Long addComment(@Valid @RequestBody PostCommentAddDTO dto) {
        Long userId = getCurrentUserId();
        return postCommentService.addComment(dto, userId);
    }

    /**
     * 修改评论
     */
    @PutMapping
    public void updateComment(@Valid @RequestBody PostCommentUpdateDTO dto) {
        Long userId = getCurrentUserId();
        postCommentService.updateComment(dto, userId);
    }

    /**
     * 删除评论
     */
    @DeleteMapping("/{id}")
    public void deleteComment(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        postCommentService.deleteComment(id, userId);
    }

    /**
     * 查询帖子评论列表
     */
    @GetMapping("/list")
    public List<PostCommentVO> listComments(@RequestParam Long postId) {

        System.out.println("我的帖子id："+postId);
        return postCommentService.listComments(postId);
    }

    /**
     * 获取当前登录用户ID
     * 替换成你项目实际的登录认证方式
     */
    private Long getCurrentUserId() {
        // 示例：
        // return SecurityUtils.getCurrentUserId();
        throw new RuntimeException("请替换为项目中的登录用户获取方式");
    }
}
