package com.hd.ai.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "test_case_original")
@Data
public class TestCaseOriginal {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(columnDefinition = "TEXT")
    private String sheetName;
    
    @Column(columnDefinition = "TEXT")
    private String rowData; // 原始行数据（JSON格式）
    
    @Column(columnDefinition = "TEXT")
    private String content; // 测试用例内容
    
    @Column(columnDefinition = "TEXT")
    private String testCase; // 测试用例标题
    
    @Column(length = 50)
    private String status; // 状态：待处理、处理中、已完成
    
    @Column(columnDefinition = "TEXT")
    private String errorMessage;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}