package com.hd.ai.controller;

import com.hd.ai.entity.TestExecution;
import com.hd.ai.service.TestExecutionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/test-executions")
public class TestExecutionController {

    @Autowired
    private TestExecutionService testExecutionService;

    @GetMapping
    public ResponseEntity<List<TestExecution>> getAllTestExecutions() {
        return ResponseEntity.ok(testExecutionService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TestExecution> getTestExecutionById(@PathVariable Long id) {
        Optional<TestExecution> testExecution = testExecutionService.findById(id);
        return testExecution.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TestExecution> createTestExecution(@RequestBody TestExecution testExecution) {
        TestExecution created = testExecutionService.save(testExecution);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TestExecution> updateTestExecution(@PathVariable Long id, @RequestBody TestExecution testExecution) {
        TestExecution updated = testExecutionService.update(id, testExecution);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTestExecution(@PathVariable Long id) {
        testExecutionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/test-case/{testCaseId}")
    public ResponseEntity<List<TestExecution>> getTestExecutionsByTestCaseId(@PathVariable Long testCaseId) {
        return ResponseEntity.ok(testExecutionService.findByTestCaseId(testCaseId));
    }

    @GetMapping("/agent/{agentId}")
    public ResponseEntity<List<TestExecution>> getTestExecutionsByAgentId(@PathVariable Long agentId) {
        return ResponseEntity.ok(testExecutionService.findByAgentId(agentId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TestExecution>> getTestExecutionsByStatus(@PathVariable TestExecution.ExecutionStatus status) {
        return ResponseEntity.ok(testExecutionService.findByStatus(status));
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<TestExecution> startExecution(@PathVariable Long id) {
        TestExecution execution = testExecutionService.startExecution(id);
        if (execution == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(execution);
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<TestExecution> completeExecution(@PathVariable Long id, @RequestBody String actualResult) {
        TestExecution execution = testExecutionService.completeExecution(id, actualResult);
        if (execution == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(execution);
    }

    @PostMapping("/{id}/pass")
    public ResponseEntity<TestExecution> passExecution(@PathVariable Long id, @RequestBody(required = false) String actualResult) {
        TestExecution execution = testExecutionService.completeExecution(id, actualResult, TestExecution.ExecutionStatus.PASSED);
        if (execution == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(execution);
    }

    @PostMapping("/{id}/fail")
    public ResponseEntity<TestExecution> failExecution(@PathVariable Long id, @RequestBody(required = false) String actualResult) {
        TestExecution execution = testExecutionService.completeExecution(id, actualResult, TestExecution.ExecutionStatus.FAILED);
        if (execution == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(execution);
    }

    @PostMapping("/{id}/skip")
    public ResponseEntity<TestExecution> skipExecution(@PathVariable Long id) {
        TestExecution execution = testExecutionService.skipExecution(id);
        if (execution == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(execution);
    }
}