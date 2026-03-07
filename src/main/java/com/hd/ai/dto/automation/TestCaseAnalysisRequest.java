package com.hd.ai.dto.automation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 测试用例分析请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestCaseAnalysisRequest {

    /**
     * 测试用例ID
     */
    private Long testCaseId;

    /**
     * 分析版本号（可选，不传则自动生成）
     */
    private Integer analysisVersion;

    /**
     * 是否重新分析（如果为true，会删除旧的分析结果）
     */
    @Builder.Default
    private boolean reAnalyze = false;
}