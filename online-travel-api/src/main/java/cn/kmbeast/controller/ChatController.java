package cn.kmbeast.controller;

import cn.kmbeast.pojo.dto.ChatMessageDto;
import cn.kmbeast.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 智能客服聊天控制器
 */
@Slf4j
@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    /**
     * 发送聊天消息并获取回复
     *
     * @param message 用户消息
     * @return 助手回复
     */
    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> sendMessage(@RequestBody ChatMessageDto message) {
        log.info("收到用户聊天消息: {}", message.getContent());
        
        // 生成会话ID（如果没有的话）
        if (message.getConversationId() == null || message.getConversationId().isEmpty()) {
            message.setConversationId(UUID.randomUUID().toString());
        }
        
        // 设置消息ID和时间戳
        message.setMessageId(UUID.randomUUID().toString());
        message.setTimestamp(System.currentTimeMillis());
        
        // 确保角色设置正确
        message.setRole("user");
        
        // 获取助手回复
        ChatMessageDto response = chatService.sendMessage(message);
        
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", response);
        result.put("conversationId", response.getConversationId());
        
        return ResponseEntity.ok(result);
    }

    /**
     * 创建新的对话
     *
     * @return 新会话ID
     */
    @GetMapping("/new")
    public ResponseEntity<Map<String, Object>> newConversation() {
        String conversationId = UUID.randomUUID().toString();
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("conversationId", conversationId);
        
        return ResponseEntity.ok(result);
    }
} 