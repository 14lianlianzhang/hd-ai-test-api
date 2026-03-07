package com.hd.ai.controller;

import com.hd.ai.dto.automation.TestCaseAnalysisRequest;
import com.hd.ai.dto.automation.TestCaseAnalysisResponse;
import com.hd.ai.service.TestCaseAnalysisOrchestrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 测试用例分析Controller
 */
@RestController
@RequestMapping("/api/test-cases")
@Slf4j
@RequiredArgsConstructor
public class TestCaseAnalysisController {

    private final TestCaseAnalysisOrchestrationService analysisService;

    /**
     * 分析测试用例的自动化可行性
     *
     * POST /api/test-cases/{id}/analyze
     *
     * @param id 测试用例ID
     * @param request 分析请求参数
     * @return 分析结果
     */
    @PostMapping("/{id}/analyze")
    public ResponseEntity<TestCaseAnalysisResponse> analyzeTestCase(
            @PathVariable Long id,
            @RequestBody(required = false) TestCaseAnalysisRequest request) {

        log.info("Received analysis request for test case: {}", id);

        try {
            // 使用请求参数或默认值
            boolean reAnalyze = (request != null) && request.isReAnalyze();

            // 执行分析
            TestCaseAnalysisResponse response = analysisService.analyzeTestCase(id, reAnalyze);

            log.info("Analysis completed for test case: {}, automation rate: {}%",
                id, response.getAutomationRate());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to analyze test case: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 获取测试用例的分析报告
     *
     * GET /api/test-cases/{id}/analysis-report
     *
     * @param id 测试用例ID
     * @return 分析报告
     */
    @GetMapping("/{id}/analysis-report")
    public ResponseEntity<TestCaseAnalysisResponse> getAnalysisReport(@PathVariable Long id) {
        log.info("Fetching analysis report for test case: {}", id);

        try {
            TestCaseAnalysisResponse response = analysisService.getAnalysisReport(id);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to fetch analysis report for test case: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}