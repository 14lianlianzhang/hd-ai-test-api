package com.hd.ai.service;

import com.hd.ai.entity.TestExecution;
import java.util.List;
import java.util.Optional;

public interface TestExecutionService {
    List<TestExecution> findAll();
    Optional<TestExecution> findById(Long id);
    TestExecution save(TestExecution execution);
    TestExecution update(Long id, TestExecution execution);
    void delete(Long id);
    List<TestExecution> findByTestCaseId(Long testCaseId);
    List<TestExecution> findByAgentId(Long agentId);
    List<TestExecution> findByStatus(TestExecution.ExecutionStatus status);
    TestExecution startExecution(Long id);
    TestExecution completeExecution(Long id, String actualResult, TestExecution.ExecutionStatus status);
    TestExecution completeExecution(Long id, String actualResult);
    TestExecution skipExecution(Long id);
}