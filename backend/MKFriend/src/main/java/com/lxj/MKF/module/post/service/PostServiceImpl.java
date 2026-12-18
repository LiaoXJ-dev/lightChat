package com.lxj.MKF.module.post.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.lxj.MKF.module.post.entity.po.Post;
import com.lxj.MKF.module.post.entity.po.PostLike;
import com.lxj.MKF.module.post.entity.vo.PostListVo;
import com.lxj.MKF.module.post.mapper.PostLikeMapper;
import com.lxj.MKF.module.post.mapper.PostMapper;
import com.lxj.MKF.module.post.service.IPostService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements IPostService {

    @Override
    public boolean increaseViewCount(Long postId) {
        return updateCount(postId, "view_count", 1);
    }

    @Resource
    private PostLikeMapper postLikeMapper;

    /**
     * 点赞 / 取消点赞
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> toggleLike(Long postId, Long userId) {

        Map<String, Object> result = new HashMap<>();

        if (postId == null || userId == null) {
            result.put("liked", false);
            result.put("likeCount", 0);
            return result;
        }

        // 查询是否已经点赞
        LambdaQueryWrapper<PostLike> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PostLike::getPostId, postId);
        queryWrapper.eq(PostLike::getUserId, userId);

        PostLike existLike = postLikeMapper.selectOne(queryWrapper);

        boolean liked;

        if (existLike == null) {
            // 没有点赞记录：新增点赞
            PostLike postLike = new PostLike();
            postLike.setPostId(postId);
            postLike.setUserId(userId);
            postLikeMapper.insert(postLike);

            // post 表点赞数 +1
            LambdaUpdateWrapper<Post> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Post::getId, postId);
            updateWrapper.setSql("like_count = like_count + 1");
            this.update(updateWrapper);

            liked = true;
        } else {
            // 已经点赞：取消点赞
            postLikeMapper.deleteById(existLike.getId());

            // post 表点赞数 -1，不能小于 0
            LambdaUpdateWrapper<Post> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Post::getId, postId);
            updateWrapper.setSql("like_count = GREATEST(like_count - 1, 0)");
            this.update(updateWrapper);
            liked = false;
        }

        // 查询最新点赞数
        Post post = this.getById(postId);
        Integer likeCount = post == null ? 0 : post.getLikeCount();

        result.put("liked", liked);
        result.put("likeCount", likeCount);

        return result;
    }

    /**
     * 查询当前用户是否点赞
     */
    @Override
    public Map<String, Object> getLikeStatus(Long postId, Long userId) {

        Map<String, Object> result = new HashMap<>();

        if (postId == null || userId == null) {
            result.put("liked", false);
            result.put("likeCount", 0);
            return result;
        }

        // 查询点赞关系表
        LambdaQueryWrapper<PostLike> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PostLike::getPostId, postId);
        queryWrapper.eq(PostLike::getUserId, userId);

        Long count = postLikeMapper.selectCount(queryWrapper);
        boolean liked = count != null && count > 0;

        // 查询帖子最新点赞数
        Post post = this.getById(postId);
        Integer likeCount = post == null ? 0 : post.getLikeCount();

        result.put("liked", liked);
        result.put("likeCount", likeCount);

        return result;
    }

    @Override
    public boolean increaseCommentCount(Long postId) {
        return updateCount(postId, "comment_count", 1);
    }

    @Override
    public boolean decreaseCommentCount(Long postId) {
        return updateCount(postId, "comment_count", -1);
    }

    @Override
    public boolean increaseCollectCount(Long postId) {
        return updateCount(postId, "collect_count", 1);
    }

    @Override
    public boolean decreaseCollectCount(Long postId) {
        return updateCount(postId, "collect_count", -1);
    }

    @Override
    public Page<PostListVo> listPostWithLikeStatus(Long pageNum, Long pageSize, Long userId) {

        // 1. 查询 Post 实体
        Page<Post> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getStatus, 1);
        wrapper.orderByDesc(Post::getCreatedAt);

        Page<Post> postPage = this.page(page, wrapper);

        List<Post> postList = postPage.getRecords();

        if (postList == null || postList.isEmpty()) {
            Page<PostListVo> emptyPage = new Page<>(pageNum, pageSize);
            emptyPage.setTotal(postPage.getTotal());
            return emptyPage;
        }

        // 2. 收集帖子 ID
        List<Long> postIds = postList.stream()
                .map(Post::getId)
                .collect(Collectors.toList());

        // 3. 查询当前用户点赞记录
        Set<Long> likedPostIds = new HashSet<>();

        if (userId != null) {
            LambdaQueryWrapper<PostLike> likeWrapper = new LambdaQueryWrapper<>();
            likeWrapper.in(PostLike::getPostId, postIds);
            likeWrapper.eq(PostLike::getUserId, userId);

            List<PostLike> likeList = postLikeMapper.selectList(likeWrapper);

            likedPostIds.addAll(
                    likeList.stream()
                            .map(PostLike::getPostId)
                            .collect(Collectors.toSet())
            );
        }

        // 4. Post 转 PostListVo
        List<PostListVo> voList = postList.stream().map(post -> {
            PostListVo vo = new PostListVo();
            BeanUtils.copyProperties(post, vo);
            vo.setLiked(likedPostIds.contains(post.getId()));
            return vo;
        }).collect(Collectors.toList());

        // 5. 组装返回分页
        Page<PostListVo> voPage = new Page<>(
                postPage.getCurrent(),
                postPage.getSize(),
                postPage.getTotal()
        );
        voPage.setRecords(voList);

        return voPage;
    }


    /**
     * 通用计数更新
     *
     * @param postId 帖子ID
     * @param column 数据库字段名，例如 like_count
     * @param delta  变化值，正数增加，负数减少
     */
    private boolean updateCount(Long postId, String column, int delta) {
        if (postId == null) {
            return false;
        }

        LambdaUpdateWrapper<Post> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Post::getId, postId);

        if (delta > 0) {
            wrapper.setSql(column + " = " + column + " + " + delta);
        } else {
            // 减少时不能小于 0
            wrapper.setSql(column + " = GREATEST(" + column + " + " + delta + ", 0)");
        }

        return this.update(wrapper);
    }
}
