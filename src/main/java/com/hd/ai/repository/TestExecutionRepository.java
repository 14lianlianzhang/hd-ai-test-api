package com.hd.ai.repository;

import com.hd.ai.entity.TestExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestExecutionRepository extends JpaRepository<TestExecution, Long> {
    List<TestExecution> findByTestCaseId(Long testCaseId);
    List<TestExecution> findByAgentId(Long agentId);
    List<TestExecution> findByStatus(TestExecution.ExecutionStatus status);
}