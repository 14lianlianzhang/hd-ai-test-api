package com.hd.ai.service;

import com.hd.ai.entity.TestCase;
import com.hd.ai.repository.TestCaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TestCaseServiceImpl implements TestCaseService {

    @Autowired
    private TestCaseRepository testCaseRepository;

    @Override
    public List<TestCase> findAll() {
        return testCaseRepository.findAll();
    }

    @Override
    public Optional<TestCase> findById(Long id) {
        return testCaseRepository.findById(id);
    }

    @Override
    public TestCase save(TestCase testCase) {
        testCase.setUpdatedAt(LocalDateTime.now());
        return testCaseRepository.save(testCase);
    }

    @Override
    public TestCase update(Long id, TestCase testCase) {
        return testCaseRepository.findById(id).map(existing -> {
            existing.setTitle(testCase.getTitle());
            existing.setDescription(testCase.getDescription());
            existing.setCategory(testCase.getCategory());
            existing.setTags(testCase.getTags());
            existing.setContent(testCase.getContent());
            existing.setStatus(testCase.getStatus());
            existing.setUpdatedAt(LocalDateTime.now());
            return testCaseRepository.save(existing);
        }).orElse(null);
    }

    @Override
    public void delete(Long id) {
        testCaseRepository.deleteById(id);
    }

    @Override
    public List<TestCase> findByStatus(TestCase.TestStatus status) {
        return testCaseRepository.findByStatus(status);
    }

    @Override
    public List<TestCase> findByParentId(Long parentId) {
        return testCaseRepository.findByParentId(parentId);
    }

    @Override
    public List<TestCase> findByCategory(String category) {
        return testCaseRepository.findByCategory(category);
    }

    @Override
    public TestCase createNewVersion(Long parentId) {
        Optional<TestCase> parentOpt = testCaseRepository.findById(parentId);
        if (parentOpt.isEmpty()) {
            return null;
        }

        TestCase parent = parentOpt.get();
        TestCase newVersion = new TestCase();
        newVersion.setTitle(parent.getTitle());
        newVersion.setDescription(parent.getDescription());
        newVersion.setCategory(parent.getCategory());
        newVersion.setTags(parent.getTags());
        newVersion.setContent(parent.getContent());
        newVersion.setVersion(parent.getVersion() + 1);
        newVersion.setParentId(parentId);
        newVersion.setStatus(TestCase.TestStatus.DRAFT);
        newVersion.setUpdatedAt(LocalDateTime.now());

        return testCaseRepository.save(newVersion);
    }
}