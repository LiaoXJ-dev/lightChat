package com.lxj.MKF.module.chat.entity.dto;

import lombok.Data;

/**
 * 发送私信请求参数
 */
@Data
public class SendMessageDTO {

    /**
     * 接收者用户 ID
     */
    private Long receiverId;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息类型：1 文本，2 图片，3 视频
     */
    private Integer msgType;
}
