package com.hd.ai.controller;

import com.hd.ai.entity.KnowledgeSpace;
import com.hd.ai.service.KnowledgeSpaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/knowledge-spaces")
public class KnowledgeSpaceController {

    @Autowired
    private KnowledgeSpaceService knowledgeSpaceService;

    @GetMapping
    public ResponseEntity<List<KnowledgeSpace>> getAllKnowledgeSpaces() {
        return ResponseEntity.ok(knowledgeSpaceService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<KnowledgeSpace> getKnowledgeSpaceById(@PathVariable Long id) {
        Optional<KnowledgeSpace> knowledgeSpace = knowledgeSpaceService.findById(id);
        return knowledgeSpace.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<KnowledgeSpace> createKnowledgeSpace(@RequestBody KnowledgeSpace knowledgeSpace) {
        KnowledgeSpace created = knowledgeSpaceService.save(knowledgeSpace);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<KnowledgeSpace> updateKnowledgeSpace(@PathVariable Long id, @RequestBody KnowledgeSpace knowledgeSpace) {
        KnowledgeSpace updated = knowledgeSpaceService.update(id, knowledgeSpace);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteKnowledgeSpace(@PathVariable Long id) {
        knowledgeSpaceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/enabled")
    public ResponseEntity<List<KnowledgeSpace>> getEnabledKnowledgeSpaces() {
        return ResponseEntity.ok(knowledgeSpaceService.findByEnabled(true));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<KnowledgeSpace>> getKnowledgeSpacesByType(@PathVariable KnowledgeSpace.ContentType type) {
        return ResponseEntity.ok(knowledgeSpaceService.findByType(type));
    }

    @GetMapping("/chroma/{collectionId}")
    public ResponseEntity<KnowledgeSpace> getKnowledgeSpaceByChromaCollectionId(@PathVariable String collectionId) {
        Optional<KnowledgeSpace> knowledgeSpace = knowledgeSpaceService.findByChromaCollectionId(collectionId);
        return knowledgeSpace.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}