package com.hd.ai.dto.aliyun;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 阿里云AI聊天响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AliyunChatResponse {
    
    /**
     * 选择列表
     */
    private List<Choice> choices;
    
    /**
     * 模型名称
     */
    private String model;
    
    /**
     * 使用情况
     */
    private Usage usage;
    
    /**
     * ID
     */
    private String id;
    
    /**
     * 创建时间
     */
    private Long created;
    
    /**
     * 对象类型
     */
    private String object;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Choice {
        /**
         * 消息
         */
        private Message message;
        
        /**
         * 完成原因
         */
        private String finishReason;
        
        /**
         * 索引
         */
        private Integer index;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Message {
        /**
         * 角色
         */
        private String role;
        
        /**
         * 内容
         */
        private String content;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Usage {
        /**
         * 提示token数
         */
        @SerializedName("prompt_tokens")
        private Integer promptTokens;
        
        /**
         * 完成token数
         */
        @SerializedName("completion_tokens")
        private Integer completionTokens;
        
        /**
         * 总token数
         */
        @SerializedName("total_tokens")
        private Integer totalTokens;
    }
}