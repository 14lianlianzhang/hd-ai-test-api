package com.hd.ai.service;

import com.hd.ai.dto.automation.SentenceAnalysisResult;
import com.hd.ai.dto.automation.TestCaseAnalysisResponse;
import com.hd.ai.entity.TestCase;
import com.hd.ai.entity.TestCaseStepAnalysis;
import com.hd.ai.repository.TestCaseStepAnalysisRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 测试用例分析编排服务
 * 负责协调整个分析流程
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TestCaseAnalysisOrchestrationService {

    private final TestCaseService testCaseService;
    private final TestCaseStepAnalysisRepository stepAnalysisRepository;
    private final TextPreprocessingService textPreprocessingService;
    private final AliyunAiService aliyunAiService;

    /**
     * 分析测试用例的自动化可行性
     *
     * @param testCaseId 测试用例ID
     * @param reAnalyze 是否重新分析
     * @return 分析结果
     */
    @Transactional
    public TestCaseAnalysisResponse analyzeTestCase(Long testCaseId, boolean reAnalyze) {
        log.info("Starting analysis for test case: {}", testCaseId);

        // 1. 获取测试用例
        Optional<TestCase> testCaseOpt = testCaseService.findById(testCaseId);
        if (testCaseOpt.isEmpty()) {
            throw new RuntimeException("Test case not found: " + testCaseId);
        }

        TestCase testCase = testCaseOpt.get();

        // 2. 如果需要重新分析，删除旧的分析结果
        if (reAnalyze) {
            stepAnalysisRepository.deleteByTestCaseId(testCaseId);
            log.info("Deleted old analysis results for test case: {}", testCaseId);
        }

        // 3. 检查是否已经有分析结果
        List<TestCaseStepAnalysis> existingResults =
            stepAnalysisRepository.findByTestCaseIdOrderByStepIndexAsc(testCaseId);

        if (!existingResults.isEmpty() && !reAnalyze) {
            log.info("Found existing analysis results for test case: {}, count: {}", testCaseId, existingResults.size());
            return buildResponse(testCase, existingResults);
        }

        // 4. 拆分句子
        List<String> sentences = textPreprocessingService.splitIntoSentences(testCase.getContent());
        log.info("Split test case content into {} sentences", sentences.size());

        if (sentences.isEmpty()) {
            log.warn("No sentences found for test case: {}", testCaseId);
            return buildEmptyResponse(testCase);
        }

        // 5. 逐个分析句子（串行处理）
        List<TestCaseStepAnalysis> analysisResults = new ArrayList<>();
        String context = buildContext(testCase);

        for (int i = 0; i < sentences.size(); i++) {
            String sentence = sentences.get(i);
            int stepIndex = i + 1;

            log.info("Analyzing step {}/{}: {}", stepIndex, sentences.size(),
                truncate(sentence, 50));

            try {
                // 调用AI分析
                SentenceAnalysisResult aiResult =
                    aliyunAiService.analyzeSentenceForAutomation(sentence, context);

                // 转换为实体
                TestCaseStepAnalysis analysis = convertToEntity(testCaseId, stepIndex, sentence, aiResult);
                analysisResults.add(analysis);

                // 保存到数据库
                stepAnalysisRepository.save(analysis);

                // 短暂延迟，避免触发API限流
                if (i < sentences.size() - 1) {
                    try {
                        Thread.sleep(300); // 300ms延迟
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }

            } catch (Exception e) {
                log.error("Failed to analyze step {}: {}", stepIndex, sentence, e);

                // 保存失败记录
                TestCaseStepAnalysis failedAnalysis = createFailedAnalysis(testCaseId, stepIndex, sentence, e);
                analysisResults.add(failedAnalysis);
                stepAnalysisRepository.save(failedAnalysis);
            }
        }

        log.info("Analysis completed for test case: {}, analyzed {} steps", testCaseId, analysisResults.size());

        // 6. 构建响应
        return buildResponse(testCase, analysisResults);
    }

    /**
     * 获取测试用例的分析报告
     */
    public TestCaseAnalysisResponse getAnalysisReport(Long testCaseId) {
        Optional<TestCase> testCaseOpt = testCaseService.findById(testCaseId);
        if (testCaseOpt.isEmpty()) {
            throw new RuntimeException("Test case not found: " + testCaseId);
        }

        TestCase testCase = testCaseOpt.get();

        List<TestCaseStepAnalysis> analysisResults =
            stepAnalysisRepository.findByTestCaseIdOrderByStepIndexAsc(testCaseId);

        if (analysisResults.isEmpty()) {
            return buildEmptyResponse(testCase);
        }

        return buildResponse(testCase, analysisResults);
    }

    /**
     * 构建上下文信息
     */
    private String buildContext(TestCase testCase) {
        StringBuilder context = new StringBuilder();
        context.append("用例标题：").append(testCase.getTitle()).append("\n");
        if (testCase.getDescription() != null && !testCase.getDescription().isBlank()) {
            context.append("用例描述：").append(testCase.getDescription()).append("\n");
        }
        return context.toString();
    }

    /**
     * 转换AI结果为实体
     */
    private TestCaseStepAnalysis convertToEntity(Long testCaseId, int stepIndex,
        String sentence, SentenceAnalysisResult aiResult) {
        TestCaseStepAnalysis analysis = new TestCaseStepAnalysis();
        analysis.setTestCaseId(testCaseId);
        analysis.setStepContent(sentence);
        analysis.setStepIndex(stepIndex);
        analysis.setIsAutomatable(aiResult.isAutomatable());

        // 转换自动化类型
        TestCaseStepAnalysis.AutomationType type = convertAutomationType(aiResult.getAutomationType());
        analysis.setAutomationType(type);

        analysis.setReason(aiResult.getReason());
        analysis.setCodeHint(aiResult.getCodeHint());
        analysis.setConfidenceScore(aiResult.getConfidenceScore());
        analysis.setAnalysisVersion(1); // 默认版本为1

        return analysis;
    }

    /**
     * 转换自动化类型字符串为枚举
     */
    private TestCaseStepAnalysis.AutomationType convertAutomationType(String type) {
        if (type == null || type.isBlank()) {
            return TestCaseStepAnalysis.AutomationType.MANUAL_ONLY;
        }

        try {
            // 转换为大写后匹配
            String upperType = type.toUpperCase();
            return TestCaseStepAnalysis.AutomationType.valueOf(upperType);
        } catch (IllegalArgumentException e) {
            log.warn("Unknown automation type: {}, defaulting to MANUAL_ONLY", type);
            return TestCaseStepAnalysis.AutomationType.MANUAL_ONLY;
        }
    }

    /**
     * 创建失败的分析记录
     */
    private TestCaseStepAnalysis createFailedAnalysis(Long testCaseId, int stepIndex,
        String sentence, Exception e) {
        TestCaseStepAnalysis analysis = new TestCaseStepAnalysis();
        analysis.setTestCaseId(testCaseId);
        analysis.setStepContent(sentence);
        analysis.setStepIndex(stepIndex);
        analysis.setIsAutomatable(false);
        analysis.setAutomationType(TestCaseStepAnalysis.AutomationType.MANUAL_ONLY);
        analysis.setReason("分析失败: " + e.getMessage());
        analysis.setCodeHint(null);
        analysis.setConfidenceScore(0);
        analysis.setAnalysisVersion(1);

        return analysis;
    }

    /**
     * 构建响应对象
     */
    private TestCaseAnalysisResponse buildResponse(TestCase testCase,
        List<TestCaseStepAnalysis> analysisResults) {
        List<TestCaseAnalysisResponse.StepAnalysisItem> items = analysisResults.stream()
            .map(this::convertToResponseItem)
            .collect(Collectors.toList());

        // 计算统计数据
        int totalSteps = analysisResults.size();
        long automatableCount = analysisResults.stream()
            .filter(TestCaseStepAnalysis::getIsAutomatable)
            .count();
        double automationRate = totalSteps > 0 ? (automatableCount * 100.0 / totalSteps) : 0.0;

        // 计算摘要
        TestCaseAnalysisResponse.AnalysisSummary summary = buildSummary(analysisResults);

        return TestCaseAnalysisResponse.builder()
            .testCaseId(testCase.getId())
            .testCaseTitle(testCase.getTitle())
            .analysisVersion(1)
            .totalSteps(totalSteps)
            .automatableSteps((int) automatableCount)
            .automationRate(Math.round(automationRate * 100.0) / 100.0) // 保留两位小数
            .stepAnalyses(items)
            .summary(summary)
            .build();
    }

    /**
     * 构建空响应
     */
    private TestCaseAnalysisResponse buildEmptyResponse(TestCase testCase) {
        return TestCaseAnalysisResponse.builder()
            .testCaseId(testCase.getId())
            .testCaseTitle(testCase.getTitle())
            .analysisVersion(0)
            .totalSteps(0)
            .automatableSteps(0)
            .automationRate(0.0)
            .stepAnalyses(new ArrayList<>())
            .summary(TestCaseAnalysisResponse.AnalysisSummary.builder()
                .uiAutomationCount(0)
                .apiAutomationCount(0)
                .dbAutomationCount(0)
                .manualOnlyCount(0)
                .recommendation("尚未进行分析")
                .build())
            .build();
    }

    /**
     * 转换为响应项
     */
    private TestCaseAnalysisResponse.StepAnalysisItem convertToResponseItem(TestCaseStepAnalysis analysis) {
        return TestCaseAnalysisResponse.StepAnalysisItem.builder()
            .id(analysis.getId())
            .stepIndex(analysis.getStepIndex())
            .stepContent(analysis.getStepContent())
            .isAutomatable(analysis.getIsAutomatable())
            .automationType(analysis.getAutomationType().name())
            .reason(analysis.getReason())
            .codeHint(analysis.getCodeHint())
            .confidenceScore(analysis.getConfidenceScore())
            .build();
    }

    /**
     * 构建分析摘要
     */
    private TestCaseAnalysisResponse.AnalysisSummary buildSummary(List<TestCaseStepAnalysis> results) {
        long uiCount = results.stream()
            .filter(r -> r.getIsAutomatable() && r.getAutomationType() == TestCaseStepAnalysis.AutomationType.UI)
            .count();

        long apiCount = results.stream()
            .filter(r -> r.getIsAutomatable() && r.getAutomationType() == TestCaseStepAnalysis.AutomationType.API)
            .count();

        long dbCount = results.stream()
            .filter(r -> r.getIsAutomatable() && r.getAutomationType() == TestCaseStepAnalysis.AutomationType.DB)
            .count();

        long manualCount = results.stream()
            .filter(r -> !r.getIsAutomatable())
            .count();

        String recommendation = buildRecommendation(uiCount, apiCount, dbCount, manualCount);

        return TestCaseAnalysisResponse.AnalysisSummary.builder()
            .uiAutomationCount((int) uiCount)
            .apiAutomationCount((int) apiCount)
            .dbAutomationCount((int) dbCount)
            .manualOnlyCount((int) manualCount)
            .recommendation(recommendation)
            .build();
    }

    /**
     * 生成建议
     */
    private String buildRecommendation(long uiCount, long apiCount, long dbCount, long manualCount) {
        long total = uiCount + apiCount + dbCount + manualCount;
        if (total == 0) {
            return "无数据";
        }

        double automatableRate = (uiCount + apiCount + dbCount) * 100.0 / total;

        if (automatableRate >= 80) {
            return "该测试用例自动化可行性很高，建议优先实现自动化";
        } else if (automatableRate >= 50) {
            return "该测试用例部分步骤可以自动化，建议结合人工验证使用";
        } else {
            return "该测试用例自动化难度较大，建议以人工测试为主";
        }
    }

    /**
     * 截断字符串
     */
    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength) + "...";
    }
}