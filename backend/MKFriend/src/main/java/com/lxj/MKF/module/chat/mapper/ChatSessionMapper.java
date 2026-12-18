package com.lxj.MKF.module.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lxj.MKF.module.chat.entity.po.ChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {

    /**
     * 统计指定用户的未读消息总数
     *
     * @param userId 当前登录用户 ID
     * @return 未读消息总数
     */
    @Select("""
            SELECT COALESCE(SUM(
                CASE
                    WHEN user1_id = #{userId} THEN user1_unread
                    WHEN user2_id = #{userId} THEN user2_unread
                    ELSE 0
                END
            ), 0)
            FROM chat_session
            WHERE user1_id = #{userId}
               OR user2_id = #{userId}
            """)
    Integer countUnreadByUserId(@Param("userId") Long userId);

    /**
     * 查询指定用户最近的一条会话
     *
     * @param userId 当前登录用户 ID
     * @return 最近会话
     */
    @Select("""
            SELECT *
            FROM chat_session
            WHERE user1_id = #{userId}
               OR user2_id = #{userId}
            ORDER BY last_time DESC
            LIMIT 1
            """)
    ChatSession selectLatestSession(@Param("userId") Long userId);

    /**
     * 根据两个用户 ID 查询会话
     * 兼容 user1_id / user2_id 顺序不一致的情况
     *
     * @param userId   当前登录用户 ID
     * @param friendId 好友用户 ID
     * @return 会话对象，不存在返回 null
     */
    @Select("""
            SELECT id
            FROM chat_session
            WHERE (user1_id = #{userId} AND user2_id = #{friendId})
               OR (user1_id = #{friendId} AND user2_id = #{userId})
            LIMIT 1
            """)
    ChatSession selectByUserPair(@Param("userId") Long userId,
                                 @Param("friendId") Long friendId);
}
