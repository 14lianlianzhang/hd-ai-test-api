package com.hd.ai.repository;

import com.hd.ai.entity.Agent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AgentRepository extends JpaRepository<Agent, Long> {
    List<Agent> findByProvider(String provider);
    List<Agent> findByModel(String model);
    List<Agent> findByEnabled(Boolean enabled);
}