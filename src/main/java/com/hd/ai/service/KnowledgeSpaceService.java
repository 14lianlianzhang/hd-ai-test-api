package com.hd.ai.service;

import com.hd.ai.entity.KnowledgeSpace;
import java.util.List;
import java.util.Optional;

public interface KnowledgeSpaceService {
    List<KnowledgeSpace> findAll();
    Optional<KnowledgeSpace> findById(Long id);
    Optional<KnowledgeSpace> findByChromaCollectionId(String chromaCollectionId);
    KnowledgeSpace save(KnowledgeSpace space);
    KnowledgeSpace update(Long id, KnowledgeSpace space);
    void delete(Long id);
    List<KnowledgeSpace> findByType(KnowledgeSpace.ContentType type);
    List<KnowledgeSpace> findByEnabled(Boolean enabled);
    void toggleEnabled(Long id);
}