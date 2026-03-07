package com.hd.ai.controller;

import com.hd.ai.entity.TestCase;
import com.hd.ai.service.TestCaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/test-cases")
public class TestCaseController {

    @Autowired
    private TestCaseService testCaseService;

    @GetMapping
    public ResponseEntity<List<TestCase>> getAllTestCases() {
        return ResponseEntity.ok(testCaseService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TestCase> getTestCaseById(@PathVariable Long id) {
        Optional<TestCase> testCase = testCaseService.findById(id);
        return testCase.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TestCase> createTestCase(@RequestBody TestCase testCase) {
        TestCase created = testCaseService.save(testCase);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TestCase> updateTestCase(@PathVariable Long id, @RequestBody TestCase testCase) {
        TestCase updated = testCaseService.update(id, testCase);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTestCase(@PathVariable Long id) {
        testCaseService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TestCase>> getTestCasesByStatus(@PathVariable TestCase.TestStatus status) {
        return ResponseEntity.ok(testCaseService.findByStatus(status));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<TestCase>> getTestCasesByCategory(@PathVariable String category) {
        return ResponseEntity.ok(testCaseService.findByCategory(category));
    }

    @GetMapping("/parent/{parentId}")
    public ResponseEntity<List<TestCase>> getTestCasesByParentId(@PathVariable Long parentId) {
        return ResponseEntity.ok(testCaseService.findByParentId(parentId));
    }

    @PostMapping("/{parentId}/version")
    public ResponseEntity<TestCase> createNewVersion(@PathVariable Long parentId) {
        TestCase newVersion = testCaseService.createNewVersion(parentId);
        if (newVersion == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(newVersion);
    }
}