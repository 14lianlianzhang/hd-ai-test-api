package com.hd.ai.repository;

import com.hd.ai.entity.TestCaseOriginal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TestCaseOriginalRepository extends JpaRepository<TestCaseOriginal, Long> {
}