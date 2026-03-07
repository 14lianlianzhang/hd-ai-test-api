package com.hd.ai.service;

import com.hd.ai.entity.TestCase;
import java.util.List;
import java.util.Optional;

public interface TestCaseService {
    List<TestCase> findAll();
    Optional<TestCase> findById(Long id);
    TestCase save(TestCase testCase);
    TestCase update(Long id, TestCase testCase);
    void delete(Long id);
    List<TestCase> findByStatus(TestCase.TestStatus status);
    List<TestCase> findByParentId(Long parentId);
    List<TestCase> findByCategory(String category);
    TestCase createNewVersion(Long parentId);
}