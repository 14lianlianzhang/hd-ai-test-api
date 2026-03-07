package com.hd.ai.repository;

import com.hd.ai.entity.KnowledgeSpace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KnowledgeSpaceRepository extends JpaRepository<KnowledgeSpace, Long> {
    List<KnowledgeSpace> findByType(KnowledgeSpace.ContentType type);
    List<KnowledgeSpace> findByEnabled(Boolean enabled);
    Optional<KnowledgeSpace> findByChromaCollectionId(String chromaCollectionId);
}