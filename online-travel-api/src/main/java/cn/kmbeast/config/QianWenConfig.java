package cn.kmbeast.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * 通义千问大模型配置
 */
@Data
@Component
@Configuration
@ConfigurationProperties(prefix = "aliyun.qianwen")
public class QianWenConfig {
    
    /**
     * 阿里云通义千问API密钥
     */
    private String apiKey;
    
    /**
     * 模型ID，默认使用通义千问2.0
     */
    private String modelId = "qwen-plus";
    
    /**
     * 最大令牌数量
     */
    private Integer maxTokens = 2048;
    
    /**
     * 温度参数，控制生成文本的随机性
     */
    private Float temperature = 0.7f;
    
    /**
     * 重复惩罚参数
     */
    private Float repetitionPenalty = 1.0f;
} 