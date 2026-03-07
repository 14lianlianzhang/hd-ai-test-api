package com.hd.ai.service;

import com.hd.ai.entity.KnowledgeSpace;
import com.hd.ai.repository.KnowledgeSpaceRepository;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class KnowledgeSpaceServiceImpl implements KnowledgeSpaceService {

    @Autowired
    private KnowledgeSpaceRepository knowledgeSpaceRepository;

    @Value("${chroma.url:http://localhost:8000}")
    private String chromaUrl;

    private final OkHttpClient httpClient = new OkHttpClient();
    private final Gson gson = new Gson();

    @Override
    public List<KnowledgeSpace> findAll() {
        return knowledgeSpaceRepository.findAll();
    }

    @Override
    public Optional<KnowledgeSpace> findById(Long id) {
        return knowledgeSpaceRepository.findById(id);
    }

    @Override
    public Optional<KnowledgeSpace> findByChromaCollectionId(String chromaCollectionId) {
        return knowledgeSpaceRepository.findByChromaCollectionId(chromaCollectionId);
    }

    @Override
    public KnowledgeSpace save(KnowledgeSpace space) {
        space.setUpdatedAt(LocalDateTime.now());
        if (space.getEnabled() == null) {
            space.setEnabled(true);
        }

        // Create ChromaDB collection if needed
        if (space.getChromaCollectionId() == null || space.getChromaCollectionId().isEmpty()) {
            String collectionId = createChromaCollection(space.getName());
            space.setChromaCollectionId(collectionId);
        }

        return knowledgeSpaceRepository.save(space);
    }

    @Override
    public KnowledgeSpace update(Long id, KnowledgeSpace space) {
        return knowledgeSpaceRepository.findById(id).map(existing -> {
            existing.setName(space.getName());
            existing.setDescription(space.getDescription());
            existing.setType(space.getType());
            existing.setEnabled(space.getEnabled());
            existing.setUpdatedAt(LocalDateTime.now());
            return knowledgeSpaceRepository.save(existing);
        }).orElse(null);
    }

    @Override
    public void delete(Long id) {
        Optional<KnowledgeSpace> spaceOpt = knowledgeSpaceRepository.findById(id);
        if (spaceOpt.isPresent()) {
            KnowledgeSpace space = spaceOpt.get();
            // Delete ChromaDB collection
            if (space.getChromaCollectionId() != null) {
                deleteChromaCollection(space.getChromaCollectionId());
            }
            knowledgeSpaceRepository.deleteById(id);
        }
    }

    @Override
    public List<KnowledgeSpace> findByType(KnowledgeSpace.ContentType type) {
        return knowledgeSpaceRepository.findByType(type);
    }

    @Override
    public List<KnowledgeSpace> findByEnabled(Boolean enabled) {
        return knowledgeSpaceRepository.findByEnabled(enabled);
    }

    @Override
    public void toggleEnabled(Long id) {
        knowledgeSpaceRepository.findById(id).ifPresent(space -> {
            space.setEnabled(!space.getEnabled());
            space.setUpdatedAt(LocalDateTime.now());
            knowledgeSpaceRepository.save(space);
        });
    }

    private String createChromaCollection(String name) {
        try {
            String collectionName = name.replaceAll("[^a-zA-Z0-9_-]", "_").toLowerCase();
            String collectionId = UUID.randomUUID().toString();

            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("name", collectionName);
            requestBody.addProperty("id", collectionId);

            Request request = new Request.Builder()
                    .url(chromaUrl + "/api/v1/collections")
                    .post(RequestBody.create(requestBody.toString(), MediaType.parse("application/json")))
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    return collectionId;
                }
            }
        } catch (Exception e) {
            // Log error but still allow creation
        }
        return UUID.randomUUID().toString();
    }

    private void deleteChromaCollection(String collectionId) {
        try {
            Request request = new Request.Builder()
                    .url(chromaUrl + "/api/v1/collections/" + collectionId)
                    .delete()
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                // Ignore result
            }
        } catch (Exception e) {
            // Log error but don't fail
        }
    }
}