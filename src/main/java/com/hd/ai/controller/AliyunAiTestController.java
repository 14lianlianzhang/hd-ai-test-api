package com.hd.ai.controller;

import com.hd.ai.config.AliyunAiProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 阿里云AI测试控制器
 */
@RestController
@RequestMapping("/api/ai/test")
@RequiredArgsConstructor
public class AliyunAiTestController {
    
    private final AliyunAiProperties properties;
    
    /**
     * 测试配置加载
     */
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> testConfig() {
        return ResponseEntity.ok(Map.of(
            "apiKey", properties.getApiKey() != null ? 
                properties.getApiKey().substring(0, 8) + "***" : "NULL",
            "apiKeyLength", properties.getApiKey() != null ? 
                properties.getApiKey().length() : 0,
            "endpoint", properties.getEndpoint(),
            "defaultModel", properties.getDefaultModel(),
            "allowedModels", properties.getAllowedModels(),
            "temperature", properties.getChat().getTemperature(),
            "maxTokens", properties.getChat().getMaxTokens(),
            "systemPrompt", properties.getChat().getSystemPrompt()
        ));
    }
}