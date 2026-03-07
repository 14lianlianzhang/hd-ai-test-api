package com.hd.ai.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class KnowledgeSpace {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private String chromaCollectionId;
    @Enumerated(EnumType.STRING)
    private ContentType type;
    private Boolean enabled;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum ContentType { CODE, TEXT, IMAGE, DOCUMENT }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getChromaCollectionId() { return chromaCollectionId; }
    public void setChromaCollectionId(String chromaCollectionId) { this.chromaCollectionId = chromaCollectionId; }
    public ContentType getType() { return type; }
    public void setType(ContentType type) { this.type = type; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}