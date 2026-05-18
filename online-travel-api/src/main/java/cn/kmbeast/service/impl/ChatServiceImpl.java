package cn.kmbeast.service.impl;

import cn.kmbeast.config.QianWenConfig;
import cn.kmbeast.pojo.dto.ChatMessageDto;
import cn.kmbeast.service.ChatService;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

/**
 * 智能客服聊天服务实现
 */
@Slf4j
@Service
public class ChatServiceImpl implements ChatService {

    @Autowired
    private QianWenConfig qianWenConfig;
    
    private final OkHttpClient httpClient = new OkHttpClient();
    
    private static final String API_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";
    
    // 添加setter方法，用于测试
    public void setQianWenConfig(QianWenConfig qianWenConfig) {
        this.qianWenConfig = qianWenConfig;
    }
    
    /**
     * 发送消息获取回复
     * @param messageDto 用户消息
     * @return 助手回复消息
     */
    @Override
    public ChatMessageDto sendMessage(ChatMessageDto messageDto) {
        try {
            // 构建消息历史
            List<Map<String, String>> messageHistory = new ArrayList<>();
            
            // 添加系统提示语，引导模型担任智能旅游客服
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", "你是一名在湖南省怀化市芷江县的一名专业的旅游景点导游，负责回答用户关于湖南省怀化市芷江侗族自治县的景点，旅游路线，旅游攻略，芷江最新资讯信息等问题。" +
                    "请使用礼貌、专业的语气，提供准确、有用的信息。如果遇到你不确定的问题，");
            messageHistory.add(systemMessage);
            
            // 添加历史对话记录
            if (messageDto.getHistory() != null && !messageDto.getHistory().isEmpty()) {
                for (ChatMessageDto history : messageDto.getHistory()) {
                    Map<String, String> historyMessage = new HashMap<>();
                    historyMessage.put("role", history.getRole());
                    historyMessage.put("content", history.getContent());
                    messageHistory.add(historyMessage);
                }
            }
            
            // 添加当前用户消息
            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", messageDto.getContent());
            messageHistory.add(userMessage);
            
            // 构建请求参数
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", qianWenConfig.getModelId());
            requestBody.put("messages", messageHistory);
            requestBody.put("max_tokens", qianWenConfig.getMaxTokens());
            requestBody.put("temperature", qianWenConfig.getTemperature());
            requestBody.put("repetition_penalty", qianWenConfig.getRepetitionPenalty());
            
            // 构建HTTP请求
            RequestBody body = RequestBody.create(
                requestBody.toJSONString(),
                MediaType.parse("application/json; charset=utf-8")
            );
            
            Request request = new Request.Builder()
                .url(API_URL)
                .post(body)
                .addHeader("Authorization", "Bearer " + qianWenConfig.getApiKey())
                .addHeader("Content-Type", "application/json")
                .build();
            
            // 发送请求
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    log.error("请求通义千问API失败: {}", response.code());
                    throw new IOException("请求失败: " + response);
                }
                
                // 解析响应
                String responseBody = response.body().string();
                JSONObject jsonResponse = JSON.parseObject(responseBody);
                
                // 获取回复内容
                JSONObject choice = jsonResponse.getJSONArray("choices").getJSONObject(0);
                JSONObject message = choice.getJSONObject("message");
                String content = message.getString("content");
                
                // 构建并返回响应
                return ChatMessageDto.builder()
                        .messageId(UUID.randomUUID().toString())
                        .conversationId(messageDto.getConversationId())
                        .role("assistant")
                        .content(content)
                        .timestamp(System.currentTimeMillis())
                        .build();
            }
        } catch (Exception e) {
            log.error("调用通义千问API出错", e);
            
            // 返回错误消息
            return ChatMessageDto.builder()
                    .messageId(UUID.randomUUID().toString())
                    .conversationId(messageDto.getConversationId())
                    .role("assistant")
                    .content("抱歉，智能客服暂时无法回应，请稍后再试或联系电话:18474520281")
                    .timestamp(System.currentTimeMillis())
                    .build();
        }
    }
} 