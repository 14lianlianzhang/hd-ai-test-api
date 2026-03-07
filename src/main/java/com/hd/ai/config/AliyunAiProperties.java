package com.hd.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.util.List;

/**
 * 阿里云AI配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "aliyun.ai")
public class AliyunAiProperties {
    
    /**
     * API Key
     */
    private String apiKey;
    
    /**
     * API端点
     */
    private String endpoint = "https://dashscope.aliyuncs.com";
    
    /**
     * 默认模型
     */
    private String defaultModel = "qwen3.5-flash";
    
    /**
     * 模型白名单
     */
    private List<String> allowedModels;
    
    /**
     * 对话配置
     */
    private Chat chat = new Chat();
    
    @Data
    public static class Chat {
        /**
         * 系统提示词
         */
        private String systemPrompt = "你是一个AI测试平台的助手";
        
        /**
         * 温度
         */
        private Double temperature = 0.7;
        
        /**
         * 最大输出token数
         */
        private Integer maxTokens = 2000;
        
        /**
         * 启用多轮对话
         */
        private Boolean enableConversation = true;
        
        /**
         * 最大对话历史轮数
         */
        private Integer maxHistoryTurns = 10;
    }
}