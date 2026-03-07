package com.hd.ai.dto.automation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 测试用例分析响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestCaseAnalysisResponse {

    /**
     * 测试用例ID
     */
    private Long testCaseId;

    /**
     * 测试用例标题
     */
    private String testCaseTitle;

    /**
     * 分析版本号
     */
    private Integer analysisVersion;

    /**
     * 总步骤数
     */
    private Integer totalSteps;

    /**
     * 可自动化的步骤数
     */
    private Integer automatableSteps;

    /**
     * 自动化覆盖率（百分比）
     */
    private Double automationRate;

    /**
     * 步骤分析结果列表
     */
    private List<StepAnalysisItem> stepAnalyses;

    /**
     * 分析摘要
     */
    private AnalysisSummary summary;

    /**
     * 单个步骤分析项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StepAnalysisItem {
        private Long id;
        private Integer stepIndex;
        private String stepContent;
        private Boolean isAutomatable;
        private String automationType;
        private String reason;
        private String codeHint;
        private Integer confidenceScore;
    }

    /**
     * 分析摘要
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnalysisSummary {
        private int uiAutomationCount;
        private int apiAutomationCount;
        private int dbAutomationCount;
        private int manualOnlyCount;
        private String recommendation;
    }
}