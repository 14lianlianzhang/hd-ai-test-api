package com.hd.ai.repository;

import com.hd.ai.entity.TestCaseCorrected;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TestCaseCorrectedRepository extends JpaRepository<TestCaseCorrected, Long> {
}