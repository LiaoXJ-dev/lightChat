package com.lxj.MKF.module.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lxj.MKF.module.chat.entity.po.ChatMessage;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
}
