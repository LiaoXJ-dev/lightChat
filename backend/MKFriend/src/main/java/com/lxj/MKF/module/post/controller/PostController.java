package com.lxj.MKF.module.post.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.lxj.MKF.common.result.Result;
import com.lxj.MKF.module.post.entity.dto.postDto.PostLikeDto;
import com.lxj.MKF.module.post.entity.po.Post;
import com.lxj.MKF.module.post.entity.vo.PostListVo;
import com.lxj.MKF.module.post.service.IPostService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("/post")
public class PostController {

    @Resource
    private IPostService postService;

    /**
     * 新增帖子
     */
    @PostMapping("/submit")
    public Result<String> add(@RequestBody Post post) {
        boolean save = postService.save(post);
        return save ? Result.success("新增成功") : Result.error("新增失败");
    }

    /**
     * 根据 id 查询单条帖子
     */
    @GetMapping("/{id}")
    public Result<Post> getById(@PathVariable Long id) {
        Post post = postService.getById(id);
        return Result.success(post);
    }

    /**
     * 分页列表（可以加 status 筛选）
     * @param pageNum 页码
     * @param pageSize 每页条数
     */
    @GetMapping("/list")
    public Result<Page<PostListVo>> listPage(
            @RequestParam(defaultValue = "1") Long pageNum,
            @RequestParam(defaultValue = "10") Long pageSize,
            @RequestParam(required = false) Long userId) {

        System.out.println(userId+"我的userid");
        Page<PostListVo> pageData =
                postService.listPostWithLikeStatus(pageNum, pageSize, userId);

        return Result.success(pageData);
    }


    /**
     * 修改帖子
     */
    @PutMapping
    public Result<Void> update(@RequestBody Post post) {
        boolean update = postService.updateById(post);
        return update ? Result.success() : Result.error("修改失败");
    }

    /**
     * 删除帖子
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean remove = postService.removeById(id);
        return remove ? Result.success() : Result.error("删除失败");
    }





    /**
     * 增加浏览量
     */
    @PostMapping("/view/{id}")
    public Result<Void> increaseView(@PathVariable Long id) {
        boolean success = postService.increaseViewCount(id);
        return success ? Result.success() : Result.error("浏览量更新失败");
    }

    /**
     * 点赞/取消点赞
     */
    @PostMapping("/like")
    public Result<Void> increaseLike(@RequestBody PostLikeDto postLikeDto) {
        System.out.println("我的id："+postLikeDto.getId()+"用户id："+postLikeDto.getUserId());
        Map<String, Object> map = postService.toggleLike(postLikeDto.getId(), postLikeDto.getUserId());
        System.out.println(map);
        return Result.success() ;
    }


    /**
     * 增加评论数
     */
    @PostMapping("/comment/{id}")
    public Result<Void> increaseComment(@PathVariable Long id) {
        boolean success = postService.increaseCommentCount(id);
        return success ? Result.success() : Result.error("评论数更新失败");
    }

    /**
     * 减少评论数
     */
    @PostMapping("/comment/delete/{id}")
    public Result<Void> decreaseComment(@PathVariable Long id) {
        boolean success = postService.decreaseCommentCount(id);
        return success ? Result.success() : Result.error("评论数更新失败");
    }

    /**
     * 收藏
     */
    @PostMapping("/collect/{id}")
    public Result<Void> increaseCollect(@PathVariable Long id) {
        boolean success = postService.increaseCollectCount(id);
        return success ? Result.success() : Result.error("收藏失败");
    }

    /**
     * 取消收藏
     */
    @PostMapping("/uncollect/{id}")
    public Result<Void> decreaseCollect(@PathVariable Long id) {
        boolean success = postService.decreaseCollectCount(id);
        return success ? Result.success() : Result.error("取消收藏失败");
    }
}
