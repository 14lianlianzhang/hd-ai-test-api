package com.hd.ai.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "test_case_corrected")
@Data
public class TestCaseCorrected {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(columnDefinition = "TEXT")
    private String originalContent; // 原始内容
    
    @Column(columnDefinition = "TEXT")
    private String correctedContent; // AI矫正后的内容
    
    @Column(columnDefinition = "TEXT")
    private String codeSnippet; // 生成的代码片段
    
    @Column(length = 50)
    private String language; // 编程语言：python, java, android, appium等
    
    @Column(length = 20)
    private String executable; // 是否可执行：true/false
    
    @Column(columnDefinition = "TEXT")
    private String analysis; // AI分析结果
    
    @Column(columnDefinition = "TEXT")
    private String reason; // 不能执行的原因
    
    @Column(columnDefinition = "TEXT")
    private String excelData; // Excel导出数据（JSON格式）
    
    @Column(columnDefinition = "TEXT")
    private String mdData; // Markdown导出数据
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}