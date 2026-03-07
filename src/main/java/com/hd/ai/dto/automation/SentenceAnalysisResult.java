package com.hd.ai.dto.automation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 单句自动化可行性分析结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SentenceAnalysisResult {

    /**
     * 是否可自动化
     */
    private boolean isAutomatable;

    /**
     * 自动化类型：UI/API/DB/MANUAL_ONLY
     */
    private String automationType;

    /**
     * 原因说明
     */
    private String reason;

    /**
     * 代码提示（如果是可自动化的）
     */
    private String codeHint;

    /**
     * 置信度 0-100
     */
    private int confidenceScore;

    /**
     * 原始句子（可选，用于调试）
     */
    private String originalSentence;
}