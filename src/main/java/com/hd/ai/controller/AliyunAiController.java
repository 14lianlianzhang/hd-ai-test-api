package com.hd.ai.controller;

import com.hd.ai.service.AliyunAiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 阿里云AI控制器
 */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Slf4j
public class AliyunAiController {
    
    private final AliyunAiService aliyunAiService;
    
    /**
     * 单轮对话
     */
    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Message is required"
            ));
        }
        
        try {
            String response = aliyunAiService.chat(message);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "response", response
            ));
        } catch (Exception e) {
            log.error("Chat failed", e);
            return ResponseEntity.internalServerError().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }
    
    /**
     * 多轮对话
     */
    @PostMapping("/chat/{conversationId}")
    public ResponseEntity<Map<String, Object>> chatWithConversation(
        @PathVariable String conversationId,
        @RequestBody Map<String, String> request
    ) {
        String message = request.get("message");
        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "Message is required"
            ));
        }
        
        try {
            String response = aliyunAiService.chat(conversationId, message);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "conversationId", conversationId,
                "response", response
            ));
        } catch (Exception e) {
            log.error("Chat with conversation failed", e);
            return ResponseEntity.internalServerError().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }
    
    /**
     * 获取对话历史
     */
    @GetMapping("/conversation/{conversationId}/history")
    public ResponseEntity<Map<String, Object>> getConversationHistory(
        @PathVariable String conversationId
    ) {
        List<String> history = aliyunAiService.getConversationHistory(conversationId);
        return ResponseEntity.ok(Map.of(
            "success", true,
            "conversationId", conversationId,
            "history", history
        ));
    }
    
    /**
     * 清除对话历史
     */
    @DeleteMapping("/conversation/{conversationId}")
    public ResponseEntity<Map<String, Object>> clearConversation(
        @PathVariable String conversationId
    ) {
        aliyunAiService.clearConversation(conversationId);
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Conversation history cleared"
        ));
    }
    
    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "Aliyun AI Integration",
            "message", "Aliyun AI service is running"
        ));
    }
}