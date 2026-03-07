package com.hd.ai.controller;

import com.hd.ai.dto.automation.SentenceAnalysisResult;
import com.hd.ai.service.AliyunAiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * MVP测试Controller - 用于验证AI分析功能
 */
@RestController
@RequestMapping("/api/mvp")
@Slf4j
public class MvpTestController {

    @Autowired
    private AliyunAiService aliyunAiService;

    /**
     * 测试单句分析
     */
    @PostMapping("/analyze-sentence")
    public SentenceAnalysisResult analyzeSentence(@RequestBody Map<String, String> request) {
        String sentence = request.get("sentence");
        String context = request.get("context");

        log.info("MVP Test - Analyzing sentence: {}", sentence);

        SentenceAnalysisResult result = aliyunAiService.analyzeSentenceForAutomation(sentence, context);
        result.setOriginalSentence(sentence);

        log.info("MVP Test - Result: isAutomatable={}, type={}, reason={}",
            result.isAutomatable(), result.getAutomationType(), result.getReason());

        return result;
    }

    /**
     * 批量测试多个句子
     */
    @PostMapping("/analyze-batch")
    public Map<String, Object> analyzeBatch(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        result.put("testType", "sentence-level-analysis");

        return result;
    }
}