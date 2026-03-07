package com.hd.ai.repository;

import com.hd.ai.entity.TestCaseStepAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 测试用例步骤分析结果Repository
 */
@Repository
public interface TestCaseStepAnalysisRepository extends JpaRepository<TestCaseStepAnalysis, Long> {

    /**
     * 根据测试用例ID查找所有分析结果
     */
    List<TestCaseStepAnalysis> findByTestCaseId(Long testCaseId);

    /**
     * 根据测试用例ID和版本号查找分析结果
     */
    List<TestCaseStepAnalysis> findByTestCaseIdAndAnalysisVersion(Long testCaseId, Integer analysisVersion);

    /**
     * 删除指定测试用例的所有分析结果
     */
    void deleteByTestCaseId(Long testCaseId);

    /**
     * 根据测试用例ID查找，并按步骤索引排序
     */
    List<TestCaseStepAnalysis> findByTestCaseIdOrderByStepIndexAsc(Long testCaseId);
}