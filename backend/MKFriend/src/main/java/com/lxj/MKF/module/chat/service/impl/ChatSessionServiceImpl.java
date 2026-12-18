package com.lxj.MKF.module.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.lxj.MKF.module.chat.entity.po.ChatSession;
import com.lxj.MKF.module.chat.entity.vo.ChatSessionVO;
import com.lxj.MKF.module.chat.mapper.ChatSessionMapper;
import com.lxj.MKF.module.chat.service.ChatSessionService;
import com.lxj.MKF.module.user.entity.po.User;
import com.lxj.MKF.module.user.service.Userservice;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ChatSessionServiceImpl
        extends ServiceImpl<ChatSessionMapper, ChatSession>
        implements ChatSessionService {

    @Resource
    private Userservice userservice;

    @Resource
    private ChatSessionMapper chatSessionMapper;

    /**
     * 获取或创建两个用户之间的会话
     *
     * @param userId   当前登录用户 ID
     * @param friendId 好友用户 ID
     * @return 会话实体
     */
    @Override
    public ChatSession getOrCreateSession(Long userId, Long friendId) {
        if (userId == null || friendId == null) {
            throw new RuntimeException("用户ID不能为空");
        }

        if (userId.equals(friendId)) {
            throw new RuntimeException("不能和自己创建会话");
        }

        // 统一双方 ID 顺序，保证 1-3 和 3-1 是同一条会话
        Long user1Id = Math.min(userId, friendId);
        Long user2Id = Math.max(userId, friendId);

        // 查询已有会话
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatSession::getUser1Id, user1Id)
                .eq(ChatSession::getUser2Id, user2Id)
                .last("LIMIT 1");

        ChatSession session = this.getOne(wrapper);

        if (session != null) {
            return session;
        }

        // 不存在则创建新会话
        session = new ChatSession();
        session.setUser1Id(user1Id);
        session.setUser2Id(user2Id);
        session.setLastMsg("");
        session.setLastTime(LocalDateTime.now());
        session.setUser1Unread(0);
        session.setUser2Unread(0);
        session.setCreatedAt(LocalDateTime.now());

        this.save(session);

        return session;
    }

    /**
     * 查询当前用户的会话列表
     *
     * @param userId 当前用户 ID
     * @return 会话列表
     */
    @Override
    public List<ChatSessionVO> listSessions(Long userId) {
        // 1. 查询当前用户参与的所有会话
        // 当前用户可能是 user1_id，也可能是 user2_id
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w
                        .eq(ChatSession::getUser1Id, userId)
                        .or()
                        .eq(ChatSession::getUser2Id, userId)
                )
                .orderByDesc(ChatSession::getLastTime);

        List<ChatSession> sessions = this.list(wrapper);

        if (sessions == null || sessions.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. 收集所有对方用户 ID
        List<Long> otherUserIds = sessions.stream()
                .map(session -> {
                    if (userId.equals(session.getUser1Id())) {
                        return session.getUser2Id();
                    } else {
                        return session.getUser1Id();
                    }
                })
                .distinct()
                .collect(Collectors.toList());

        // 3. 批量查询对方用户信息，只查询 id、username、image
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.select(User::getId, User::getUsername, User::getImage)
                .in(User::getId, otherUserIds);

        List<User> userList = userservice.list(userWrapper);

        // 4. 转成 Map，方便根据对方用户 ID 获取用户信息
        Map<Long, User> userMap = userList.stream()
                .collect(Collectors.toMap(User::getId, user -> user));

        // 5. 组装 VO
        List<ChatSessionVO> result = new ArrayList<>();

        for (ChatSession session : sessions) {
            Long otherUserId;
            Integer unreadCount;

            // 判断当前用户是会话中的哪一方
            if (userId.equals(session.getUser1Id())) {
                // 当前用户是 user1，对方是 user2
                otherUserId = session.getUser2Id();
                unreadCount = session.getUser1Unread();
            } else {
                // 当前用户是 user2，对方是 user1
                otherUserId = session.getUser1Id();
                unreadCount = session.getUser2Unread();
            }

            ChatSessionVO vo = new ChatSessionVO();
            vo.setId(session.getId());
            vo.setOtherUserId(otherUserId);
            vo.setLastMsg(session.getLastMsg());
            vo.setLastTime(session.getLastTime());
            vo.setUnreadCount(unreadCount);

            // 查询对方用户的用户名和头像
            User otherUser = userMap.get(otherUserId);
            if (otherUser != null) {
                vo.setOtherUserName(otherUser.getUsername());
                vo.setOtherAvatar(otherUser.getImage());
            }

            result.add(vo);
        }

        System.out.println("我的会话列表，用户信息和头像：" + result);
        return result;
    }

    /**
     * 统计当前用户未读消息总数
     *
     * @param userId 当前登录用户 ID
     * @return 未读消息总数
     */
    @Override
    public Integer countUnreadByUserId(Long userId) {
        return baseMapper.countUnreadByUserId(userId);
    }

    /**
     * 查询当前用户最近的一条会话
     *
     * @param userId 当前登录用户 ID
     * @return 最近会话
     */
    @Override
    public ChatSession getLatestSession(Long userId) {
        return baseMapper.selectLatestSession(userId);
    }

    /**
     * 更新会话最后消息
     *
     * @param sessionId 会话 ID
     * @param senderId  发送者 ID
     * @param content   消息内容
     * @param msgType   消息类型
     */
    @Override
    public void updateLastMessage(Long sessionId, Long senderId, String content, Integer msgType) {
        ChatSession session = this.getById(sessionId);

        if (session == null) {
            return;
        }

        // 图片、视频消息可以显示为 [图片]、[视频]
        String displayMsg = content;

        if (msgType != null && msgType == 2) {
            displayMsg = "[图片]";
        } else if (msgType != null && msgType == 3) {
            displayMsg = "[视频]";
        }

        session.setLastMsg(displayMsg);
        session.setLastTime(LocalDateTime.now());

        // 发送者自己的未读数不变，接收者未读数 +1
        if (session.getUser1Id().equals(senderId)) {
            // 当前发送者是 user1，接收者是 user2
            session.setUser2Unread(
                    session.getUser2Unread() == null ? 1 : session.getUser2Unread() + 1
            );
        } else if (session.getUser2Id().equals(senderId)) {
            // 当前发送者是 user2，接收者是 user1
            session.setUser1Unread(
                    session.getUser1Unread() == null ? 1 : session.getUser1Unread() + 1
            );
        }

        this.updateById(session);
    }

    /**
     * 标记当前用户在该会话中的未读消息为已读
     *
     * @param sessionId 会话 ID
     * @param userId    当前用户 ID
     */
    @Override
    public void markRead(Long sessionId, Long userId) {
        ChatSession session = this.getById(sessionId);

        if (session == null) {
            return;
        }

        if (session.getUser1Id().equals(userId)) {
            session.setUser1Unread(0);
        } else if (session.getUser2Id().equals(userId)) {
            session.setUser2Unread(0);
        }

        this.updateById(session);
    }
}
