package com.hd.ai.service;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.hd.ai.config.AliyunAiProperties;
import com.hd.ai.dto.aliyun.AliyunChatRequest;
import com.hd.ai.dto.aliyun.AliyunChatResponse;
import com.hd.ai.dto.automation.SentenceAnalysisResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.regex.Pattern;

/**
 * 阿里云AI服务
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AliyunAiService {

    private final AliyunAiProperties properties;
    private final OkHttpClient httpClient = new OkHttpClient();
    private final Gson gson = new Gson();

    /**
     * 对话历史存储（会话ID -> 消息列表）
     */
    private final Map<String, List<AliyunChatRequest.Message>> conversationHistory =
        new ConcurrentHashMap<>();

    /**
     * 分析单句自动化可行性
     *
     * @param sentence 测试步骤句子
     * @param context 上下文信息（用例标题、前置条件等）
     * @return 分析结果
     */
    public SentenceAnalysisResult analyzeSentenceForAutomation(String sentence, String context) {
        // 构建专用Prompt
        String prompt = buildAutomationAnalysisPrompt(sentence, context);

        // 使用独立的系统提示词
        String systemPrompt = "你是一个资深测试自动化专家（SDET）。你的任务是判断测试步骤是否适合代码自动化。";

        // 构建请求
        List<AliyunChatRequest.Message> messages = Arrays.asList(
            AliyunChatRequest.Message.builder()
                .role("system")
                .content(systemPrompt)
                .build(),
            AliyunChatRequest.Message.builder()
                .role("user")
                .content(prompt)
                .build()
        );

        AliyunChatRequest request = AliyunChatRequest.builder()
            .model(properties.getDefaultModel())
            .messages(messages)
            .temperature(0.3) // 使用较低的温度以获得更稳定的结果
            .maxTokens(500)
            .stream(false)
            .build();

        try {
            // 发送请求
            String responseJson = sendRequest(request);

            // 解析响应
            AliyunChatResponse response = gson.fromJson(responseJson, AliyunChatResponse.class);
            String aiResponse = response.getChoices().get(0).getMessage().getContent();

            log.debug("AI raw response for sentence '{}': {}", sentence, aiResponse);

            // 清洗AI响应（去除可能的markdown标记）
            String cleanedJson = cleanJsonResponse(aiResponse);

            log.debug("Cleaned JSON: {}", cleanedJson);

            // 解析JSON
            SentenceAnalysisResult result = parseAnalysisResult(cleanedJson);

            log.debug("Parsed result: isAutomatable={}, type={}",
                result.isAutomatable(), result.getAutomationType());

            // 记录使用情况
            log.info("AI Analysis - Sentence: {}, Automatable: {}, Type: {}",
                truncate(sentence, 30), result.isAutomatable(), result.getAutomationType());

            return result;

        } catch (Exception e) {
            log.error("Failed to analyze sentence: {}", sentence, e);
            // 返回失败结果
            return SentenceAnalysisResult.builder()
                .isAutomatable(false)
                .automationType("MANUAL_ONLY")
                .reason("AI分析失败: " + e.getMessage())
                .codeHint(null)
                .confidenceScore(0)
                .build();
        }
    }

    /**
     * 构建自动化分析Prompt
     */
    private String buildAutomationAnalysisPrompt(String sentence, String context) {
        StringBuilder prompt = new StringBuilder();

        if (context != null && !context.isBlank()) {
            prompt.append("用例上下文：\n").append(context).append("\n\n");
        }

        prompt.append("请分析以下测试步骤句子是否适合代码自动化：\n\n");
        prompt.append("句子：\"").append(sentence).append("\"\n\n");
        prompt.append("请严格按照以下JSON格式返回，不要包含markdown标记或其他解释文字：\n\n");
        prompt.append("{\n");
        prompt.append("  \"isAutomatable\": true/false,\n");
        prompt.append("  \"type\": \"UI\" | \"API\" | \"DB\" | \"MANUAL_ONLY\",\n");
        prompt.append("  \"reason\": \"简短的原因，如果是MANUAL_ONLY，请说明具体阻碍（如：需人工肉眼比对验证码、需插拔物理设备等）\",\n");
        prompt.append("  \"codeHint\": \"如果可自动化，给出使用的技术栈建议（如：Selenium click, RestAssured GET），否则为null\"\n");
        prompt.append("}");

        return prompt.toString();
    }

    /**
     * 清洗AI返回的JSON（去除可能的markdown标记）
     */
    private String cleanJsonResponse(String response) {
        if (response == null || response.isBlank()) {
            return "{}";
        }

        // 去除可能的markdown代码块标记
        response = response.trim();
        if (response.startsWith("```json")) {
            response = response.substring(7);
        } else if (response.startsWith("```")) {
            response = response.substring(3);
        }

        if (response.endsWith("```")) {
            response = response.substring(0, response.length() - 3);
        }

        // 去除可能的换行符和多余空格
        response = response.trim();

        return response;
    }

    /**
     * 解析分析结果
     */
    private SentenceAnalysisResult parseAnalysisResult(String jsonStr) {
        try {
            // 尝试解析JSON
            return gson.fromJson(jsonStr, SentenceAnalysisResult.class);
        } catch (JsonSyntaxException e) {
            log.warn("Failed to parse JSON response: {}, trying to extract JSON content...", jsonStr);

            // 尝试从文本中提取JSON
            String extractedJson = extractJsonFromString(jsonStr);
            if (!extractedJson.equals("{}")) {
                try {
                    return gson.fromJson(extractedJson, SentenceAnalysisResult.class);
                } catch (JsonSyntaxException e2) {
                    log.error("Failed to parse extracted JSON: {}", extractedJson);
                }
            }

            // 如果都失败了，返回默认值
            return SentenceAnalysisResult.builder()
                .isAutomatable(false)
                .automationType("MANUAL_ONLY")
                .reason("AI返回格式错误，无法解析")
                .codeHint(null)
                .confidenceScore(0)
                .build();
        }
    }

    /**
     * 从字符串中提取JSON
     */
    private String extractJsonFromString(String text) {
        // 查找第一个 { 和最后一个 }
        int firstBrace = text.indexOf('{');
        int lastBrace = text.lastIndexOf('}');

        if (firstBrace >= 0 && lastBrace > firstBrace) {
            return text.substring(firstBrace, lastBrace + 1);
        }

        return "{}";
    }

    /**
     * 截断字符串用于日志
     */
    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength) + "...";
    }
    
    /**
     * 单轮对话
     */
    public String chat(String userMessage) {
        return chat(null, userMessage);
    }
    
    /**
     * 带会话ID的对话
     */
    public String chat(String conversationId, String userMessage) {
        // 验证模型
        String model = properties.getDefaultModel();
        if (!isModelAllowed(model)) {
            throw new IllegalArgumentException("Model not allowed: " + model);
        }
        
        // 构建消息列表
        List<AliyunChatRequest.Message> messages = buildMessages(conversationId, userMessage);
        
        // 构建请求
        AliyunChatRequest request = AliyunChatRequest.builder()
            .model(model)
            .messages(messages)
            .temperature(properties.getChat().getTemperature())
            .maxTokens(properties.getChat().getMaxTokens())
            .stream(false)
            .build();
        
        try {
            // 发送请求
            String responseJson = sendRequest(request);
            
            // 解析响应
            AliyunChatResponse response = gson.fromJson(responseJson, AliyunChatResponse.class);
            
            // 提取回复
            String assistantMessage = response.getChoices().get(0).getMessage().getContent();
            
            // 更新对话历史
            if (properties.getChat().getEnableConversation() && conversationId != null) {
                updateConversationHistory(conversationId, userMessage, assistantMessage);
            }
            
            // 记录使用情况
            log.info("AI Chat - Model: {}, Tokens: {}", model, response.getUsage());
            
            return assistantMessage;
            
        } catch (IOException e) {
            log.error("AI chat failed", e);
            throw new RuntimeException("AI chat failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * 构建消息列表
     */
    private List<AliyunChatRequest.Message> buildMessages(String conversationId, String userMessage) {
        List<AliyunChatRequest.Message> messages = new ArrayList<>();
        
        // 添加系统提示词
        messages.add(AliyunChatRequest.Message.builder()
            .role("system")
            .content(properties.getChat().getSystemPrompt())
            .build());
        
        // 添加对话历史
        if (properties.getChat().getEnableConversation() && conversationId != null) {
            List<AliyunChatRequest.Message> history = conversationHistory.get(conversationId);
            if (history != null) {
                messages.addAll(history);
            }
        }
        
        // 添加用户消息
        messages.add(AliyunChatRequest.Message.builder()
            .role("user")
            .content(userMessage)
            .build());
        
        return messages;
    }
    
    /**
     * 发送请求
     */
    private String sendRequest(AliyunChatRequest request) throws IOException {
        String url = properties.getEndpoint() + "/compatible-mode/v1/chat/completions";
        
        // 临时调试：打印API Key长度
        String apiKey = properties.getApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            log.error("API Key is null or empty! Using fallback key.");
            apiKey = "sk-7eca89e971e94c138fd0fb461083385b"; // 临时硬编码
        }
        
        RequestBody body = RequestBody.create(
            gson.toJson(request),
            MediaType.parse("application/json; charset=utf-8")
        );
        
        Request httpRequest = new Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer " + apiKey)
            .addHeader("Content-Type", "application/json")
            .post(body)
            .build();
        
        try (Response response = httpClient.newCall(httpRequest).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected response code: " + response.code());
            }
            return response.body().string();
        }
    }
    
    /**
     * 更新对话历史
     */
    private void updateConversationHistory(String conversationId, String userMessage, String assistantMessage) {
        List<AliyunChatRequest.Message> history = conversationHistory.computeIfAbsent(
            conversationId, k -> new ArrayList<>()
        );
        
        // 添加用户消息
        history.add(AliyunChatRequest.Message.builder()
            .role("user")
            .content(userMessage)
            .build());
        
        // 添加助手消息
        history.add(AliyunChatRequest.Message.builder()
            .role("assistant")
            .content(assistantMessage)
            .build());
        
        // 限制历史长度
        int maxTurns = properties.getChat().getMaxHistoryTurns();
        if (history.size() > maxTurns * 2) { // 每轮对话包含用户和助手两条消息
            history = history.subList(history.size() - maxTurns * 2, history.size());
            conversationHistory.put(conversationId, history);
        }
    }
    
    /**
     * 检查模型是否在白名单中
     */
    private boolean isModelAllowed(String model) {
        if (properties.getAllowedModels() == null || properties.getAllowedModels().isEmpty()) {
            return true; // 如果没有配置白名单，允许所有模型
        }
        return properties.getAllowedModels().contains(model);
    }
    
    /**
     * 清除对话历史
     */
    public void clearConversation(String conversationId) {
        conversationHistory.remove(conversationId);
        log.info("Conversation history cleared for: {}", conversationId);
    }
    
    /**
     * 获取对话历史
     */
    public List<String> getConversationHistory(String conversationId) {
        List<AliyunChatRequest.Message> history = conversationHistory.get(conversationId);
        if (history == null) {
            return Collections.emptyList();
        }
        return history.stream()
            .map(msg -> msg.getRole() + ": " + msg.getContent())
            .collect(Collectors.toList());
    }
}