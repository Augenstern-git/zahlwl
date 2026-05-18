package cn.kmbeast.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 聊天消息数据传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageDto {
    
    /**
     * 消息ID
     */
    private String messageId;
    
    /**
     * 会话ID
     */
    private String conversationId;
    
    /**
     * 发送者类型：user-用户, assistant-助手
     */
    private String role;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 历史消息列表，用于维持上下文
     */
    private List<ChatMessageDto> history;
    
    /**
     * 创建时间戳
     */
    private Long timestamp;
    
    /**
     * 用户ID
     */
    private Long userId;
} 