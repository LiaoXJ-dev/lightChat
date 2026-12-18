package com.lxj.MKF.module.chat.controller;

import com.lxj.MKF.common.context.UserContext;
import com.lxj.MKF.common.result.Result;
import com.lxj.MKF.module.chat.entity.dto.MarkReadDto;
import com.lxj.MKF.module.chat.entity.dto.SendMessageDTO;
import com.lxj.MKF.module.chat.entity.po.ChatMessage;
import com.lxj.MKF.module.chat.entity.po.ChatSession;
import com.lxj.MKF.module.chat.entity.vo.ChatSessionVO;
import com.lxj.MKF.module.chat.service.ChatMessageService;
import com.lxj.MKF.module.chat.service.ChatSessionService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chat")
public class ChatController {

    @Resource
    private ChatSessionService chatSessionService;

    @Resource
    private ChatMessageService chatMessageService;

    /**
     * 发送私信
     *
     * 请求体：
     * {
     *   "receiverId": 5,
     *   "content": "你好",
     *   "msgType": 1
     * }
     */
    @PostMapping("/send")
    public ChatMessage sendMessage(@RequestBody SendMessageDTO dto) {
        System.out.println("到这里了"+dto);
        Long senderId = UserContext.getUserId();
        return chatMessageService.sendMessage(senderId, dto);
    }

    /**
     * 查询当前用户的会话列表
     */
    @GetMapping("/sessions")
    public List<ChatSessionVO> listSessions() {
        Long userId = UserContext.getUserId();
        return chatSessionService.listSessions(userId);
    }

    /**
     * 查询某个会话的聊天记录
     */
    @GetMapping("/messages/{sessionId}")
    public Result<List<ChatMessage>> listMessages(@PathVariable Long sessionId) {
        Long userId = UserContext.getUserId();

        // 校验当前用户是否属于该会话
        ChatSession session = chatSessionService.getById(sessionId);

        if (session == null) {
            throw new RuntimeException("会话不存在");
        }

        if (!userId.equals(session.getUser1Id())
                && !userId.equals(session.getUser2Id())) {
            throw new RuntimeException("无权查看该会话记录");
        }

        List<ChatMessage> messages = chatMessageService.listMessages(sessionId);
        return Result.success(messages);
    }

    /**
     * 获取当前用户未读消息总数
     */
    @GetMapping("/unread/count")
    public Result<Integer> countUnread() {
        Long userId = UserContext.getUserId();
        Integer count = chatSessionService.countUnreadByUserId(userId);

        if (count == null) {
            count = 0;
        }

        return Result.success(count);
    }

    /**
     * 获取当前用户最近的一条会话
     */
    @GetMapping("/latest")
    public Result<ChatSession> getLatestSession() {
        Long userId = UserContext.getUserId();
        ChatSession session = chatSessionService.getLatestSession(userId);
        return Result.success(session);
    }

    /**
     * 标记会话已读
     */
    @PostMapping("/read")
    public Result<?> markRead( @RequestBody MarkReadDto markReadDto) {
        Long userId = UserContext.getUserId();

        System.out.println("会话id："+markReadDto.getSessionid()+"用户id："+userId);
        chatSessionService.markRead(markReadDto.getSessionid(), userId);
        return Result.success();
    }

    /**
     * 根据好友 ID 获取或创建会话
     *
     * GET /chat/session/getOrCreate?friendId=3
     */
    @GetMapping("/session/getOrCreate")
    public Result<ChatSession> getOrCreateSession(@RequestParam Long friendId) {
        Long userId = UserContext.getUserId();
        ChatSession session = chatSessionService.getOrCreateSession(userId, friendId);
        return Result.success(session);
    }

    // test
    @GetMapping("/tes")
    public Result test(){
        return Result.success();
    }


}
