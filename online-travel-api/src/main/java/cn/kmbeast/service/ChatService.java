package cn.kmbeast.service;

import cn.kmbeast.pojo.dto.ChatMessageDto;

/**
 * 智能客服聊天服务接口
 */
public interface ChatService {

    /**
     * 发送消息获取回复
     * @param message 用户消息
     * @return 助手回复消息
     */
    ChatMessageDto sendMessage(ChatMessageDto message);
} 