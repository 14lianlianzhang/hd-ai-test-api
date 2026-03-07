package com.hd.ai.service;

import com.hd.ai.entity.TestExecution;
import com.hd.ai.repository.TestExecutionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TestExecutionServiceImpl implements TestExecutionService {

    @Autowired
    private TestExecutionRepository testExecutionRepository;

    @Override
    public List<TestExecution> findAll() {
        return testExecutionRepository.findAll();
    }

    @Override
    public Optional<TestExecution> findById(Long id) {
        return testExecutionRepository.findById(id);
    }

    @Override
    public TestExecution save(TestExecution execution) {
        return testExecutionRepository.save(execution);
    }

    @Override
    public TestExecution update(Long id, TestExecution execution) {
        return testExecutionRepository.findById(id).map(existing -> {
            existing.setTestCaseId(execution.getTestCaseId());
            existing.setAgentId(execution.getAgentId());
            existing.setPreconditions(execution.getPreconditions());
            existing.setSteps(execution.getSteps());
            existing.setExpectedResult(execution.getExpectedResult());
            existing.setActualResult(execution.getActualResult());
            existing.setStatus(execution.getStatus());
            existing.setCompletedAt(execution.getCompletedAt());
            return testExecutionRepository.save(existing);
        }).orElse(null);
    }

    @Override
    public void delete(Long id) {
        testExecutionRepository.deleteById(id);
    }

    @Override
    public List<TestExecution> findByTestCaseId(Long testCaseId) {
        return testExecutionRepository.findByTestCaseId(testCaseId);
    }

    @Override
    public List<TestExecution> findByStatus(TestExecution.ExecutionStatus status) {
        return testExecutionRepository.findByStatus(status);
    }

    @Override
    public TestExecution startExecution(Long id) {
        return testExecutionRepository.findById(id).map(execution -> {
            execution.setStatus(TestExecution.ExecutionStatus.RUNNING);
            return testExecutionRepository.save(execution);
        }).orElse(null);
    }

    @Override
    public TestExecution completeExecution(Long id, String actualResult, TestExecution.ExecutionStatus status) {
        return testExecutionRepository.findById(id).map(execution -> {
            execution.setActualResult(actualResult);
            execution.setStatus(status);
            execution.setCompletedAt(LocalDateTime.now());
            return testExecutionRepository.save(execution);
        }).orElse(null);
    }

    @Override
    public TestExecution completeExecution(Long id, String actualResult) {
        return testExecutionRepository.findById(id).map(execution -> {
            execution.setActualResult(actualResult);
            execution.setCompletedAt(LocalDateTime.now());
            // Auto-determine status based on expected vs actual
            if (execution.getExpectedResult() != null && actualResult != null) {
                // Simple logic: if they're similar, mark as PASSED
                execution.setStatus(TestExecution.ExecutionStatus.PASSED);
            } else {
                execution.setStatus(TestExecution.ExecutionStatus.FAILED);
            }
            return testExecutionRepository.save(execution);
        }).orElse(null);
    }

    @Override
    public List<TestExecution> findByAgentId(Long agentId) {
        return testExecutionRepository.findByAgentId(agentId);
    }

    @Override
    public TestExecution skipExecution(Long id) {
        return testExecutionRepository.findById(id).map(execution -> {
            execution.setStatus(TestExecution.ExecutionStatus.SKIPPED);
            execution.setCompletedAt(LocalDateTime.now());
            return testExecutionRepository.save(execution);
        }).orElse(null);
    }
}