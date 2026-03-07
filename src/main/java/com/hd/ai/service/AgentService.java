package com.hd.ai.service;

import com.hd.ai.entity.Agent;
import java.util.List;
import java.util.Optional;

public interface AgentService {
    List<Agent> findAll();
    Optional<Agent> findById(Long id);
    Agent save(Agent agent);
    Agent update(Long id, Agent agent);
    void delete(Long id);
    List<Agent> findByProvider(String provider);
    List<Agent> findByModel(String model);
    List<Agent> findByEnabled(Boolean enabled);
    void toggleEnabled(Long id);
    Agent setEnabled(Long id, Boolean enabled);
    boolean testConnection(Long id);
}