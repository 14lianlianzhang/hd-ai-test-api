package com.hd.ai.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class TestExecution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long testCaseId;
    private Long agentId;
    @Column(columnDefinition = "TEXT")
    private String preconditions;
    @Column(columnDefinition = "TEXT")
    private String steps;
    @Column(columnDefinition = "TEXT")
    private String expectedResult;
    @Column(columnDefinition = "TEXT")
    private String actualResult;
    @Enumerated(EnumType.STRING)
    private ExecutionStatus status;
    
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public enum ExecutionStatus { PENDING, RUNNING, PASSED, FAILED, SKIPPED }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTestCaseId() { return testCaseId; }
    public void setTestCaseId(Long testCaseId) { this.testCaseId = testCaseId; }
    public Long getAgentId() { return agentId; }
    public void setAgentId(Long agentId) { this.agentId = agentId; }
    public String getPreconditions() { return preconditions; }
    public void setPreconditions(String preconditions) { this.preconditions = preconditions; }
    public String getSteps() { return steps; }
    public void setSteps(String steps) { this.steps = steps; }
    public String getExpectedResult() { return expectedResult; }
    public void setExpectedResult(String expectedResult) { this.expectedResult = expectedResult; }
    public String getActualResult() { return actualResult; }
    public void setActualResult(String actualResult) { this.actualResult = actualResult; }
    public ExecutionStatus getStatus() { return status; }
    public void setStatus(ExecutionStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}