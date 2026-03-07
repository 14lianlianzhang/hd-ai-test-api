package com.hd.ai.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 测试用例步骤分析结果实体
 * 存储每个测试步骤句子的AI分析结果
 */
@Entity
@Table(name = "test_case_step_analysis")
public class TestCaseStepAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 关联的测试用例ID
     */
    @Column(name = "test_case_id", nullable = false)
    private Long testCaseId;

    /**
     * 原始句子内容
     */
    @Column(name = "step_content", columnDefinition = "TEXT", nullable = false)
    private String stepContent;

    /**
     * 句子在步骤中的顺序号（从1开始）
     */
    @Column(name = "step_index", nullable = false)
    private Integer stepIndex;

    /**
     * 是否可自动化
     */
    @Column(name = "is_automatable", nullable = false)
    private Boolean isAutomatable;

    /**
     * 自动化类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "automation_type", nullable = false)
    private AutomationType automationType;

    /**
     * AI给出的原因
     */
    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    /**
     * 代码片段提示（可选）
     */
    @Column(name = "code_hint", columnDefinition = "TEXT")
    private String codeHint;

    /**
     * 置信度 0-100
     */
    @Column(name = "confidence_score")
    private Integer confidenceScore;

    /**
     * 分析版本号（防止用例修改后分析结果过期）
     */
    @Column(name = "analysis_version")
    private Integer analysisVersion;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 自动化类型枚举
     */
    public enum AutomationType {
        UI,         // UI自动化
        API,        // API自动化
        DB,         // 数据库检查
        MANUAL_ONLY // 无法自动化
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTestCaseId() { return testCaseId; }
    public void setTestCaseId(Long testCaseId) { this.testCaseId = testCaseId; }

    public String getStepContent() { return stepContent; }
    public void setStepContent(String stepContent) { this.stepContent = stepContent; }

    public Integer getStepIndex() { return stepIndex; }
    public void setStepIndex(Integer stepIndex) { this.stepIndex = stepIndex; }

    public Boolean getIsAutomatable() { return isAutomatable; }
    public void setIsAutomatable(Boolean isAutomatable) { this.isAutomatable = isAutomatable; }

    public AutomationType getAutomationType() { return automationType; }
    public void setAutomationType(AutomationType automationType) { this.automationType = automationType; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getCodeHint() { return codeHint; }
    public void setCodeHint(String codeHint) { this.codeHint = codeHint; }

    public Integer getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(Integer confidenceScore) { this.confidenceScore = confidenceScore; }

    public Integer getAnalysisVersion() { return analysisVersion; }
    public void setAnalysisVersion(Integer analysisVersion) { this.analysisVersion = analysisVersion; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}