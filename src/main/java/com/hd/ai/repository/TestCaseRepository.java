package com.hd.ai.repository;

import com.hd.ai.entity.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestCaseRepository extends JpaRepository<TestCase, Long> {
    List<TestCase> findByStatus(TestCase.TestStatus status);
    List<TestCase> findByParentId(Long parentId);
    List<TestCase> findByCategory(String category);
}