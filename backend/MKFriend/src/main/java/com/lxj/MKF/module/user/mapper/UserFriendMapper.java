package com.lxj.MKF.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lxj.MKF.module.user.entity.po.UserFriend;
import com.lxj.MKF.module.user.entity.vo.FriendVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserFriendMapper extends BaseMapper<UserFriend> {

    /**
     * 查询用户的好友列表
     *
     * @param userId 当前登录用户 ID
     * @return 好友列表
     */
    @Select("SELECT " +
            "f.id, " +
            "f.friend_id AS friendId, " +
            "f.remark, " +
            "f.source, " +
            "f.status, " +
            "f.created_at AS createdAt, " +
            "u.username, " +
            "u.image, " +
            "u.phone " +
            "FROM user_friend f " +
            "LEFT JOIN user u ON u.id = f.friend_id " +
            "WHERE f.user_id = #{userId} " +
            "AND f.status = 1 " +
            "ORDER BY f.created_at DESC")
    List<FriendVO> selectFriendList(@Param("userId") Long userId);
    /**
     * 查询单个好友信息
     *
     * @param userId   当前用户 ID
     * @param friendId 好友 ID
     * @return 好友 VO
     */
    @Select("""
        SELECT
            f.id,
            f.friend_id AS friendId,
            f.remark,
            f.tags,
            f.source,
            f.status,
            f.created_at AS createdAt,
            u.username,
            u.image,
            u.phone
        FROM user_friend f
        LEFT JOIN user u ON u.id = f.friend_id
        WHERE f.user_id = #{userId}
          AND f.friend_id = #{friendId}
          AND f.status = 1
        LIMIT 1
        """)
    FriendVO selectFriendDetail(@Param("userId") Long userId,
                                @Param("friendId") Long friendId);

}
