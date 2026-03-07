package com.hd.ai.service;

import com.hd.ai.entity.Agent;
import com.hd.ai.repository.AgentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AgentServiceImpl implements AgentService {

    @Autowired
    private AgentRepository agentRepository;

    @Override
    public List<Agent> findAll() {
        return agentRepository.findAll();
    }

    @Override
    public Optional<Agent> findById(Long id) {
        return agentRepository.findById(id);
    }

    @Override
    public Agent save(Agent agent) {
        agent.setUpdatedAt(LocalDateTime.now());
        if (agent.getEnabled() == null) {
            agent.setEnabled(true);
        }
        return agentRepository.save(agent);
    }

    @Override
    public Agent update(Long id, Agent agent) {
        return agentRepository.findById(id).map(existing -> {
            existing.setName(agent.getName());
            existing.setProvider(agent.getProvider());
            if (agent.getApiKey() != null && !agent.getApiKey().isEmpty()) {
                existing.setApiKey(agent.getApiKey());
            }
            existing.setModel(agent.getModel());
            if (agent.getParameters() != null) {
                existing.setParameters(agent.getParameters());
            }
            existing.setEnabled(agent.getEnabled());
            existing.setUpdatedAt(LocalDateTime.now());
            return agentRepository.save(existing);
        }).orElse(null);
    }

    @Override
    public void delete(Long id) {
        agentRepository.deleteById(id);
    }

    @Override
    public List<Agent> findByProvider(String provider) {
        return agentRepository.findByProvider(provider);
    }

    @Override
    public List<Agent> findByEnabled(Boolean enabled) {
        return agentRepository.findByEnabled(enabled);
    }

    @Override
    public void toggleEnabled(Long id) {
        agentRepository.findById(id).ifPresent(agent -> {
            agent.setEnabled(!agent.getEnabled());
            agent.setUpdatedAt(LocalDateTime.now());
            agentRepository.save(agent);
        });
    }

    @Override
    public List<Agent> findByModel(String model) {
        return agentRepository.findByModel(model);
    }

    @Override
    public Agent setEnabled(Long id, Boolean enabled) {
        return agentRepository.findById(id).map(agent -> {
            agent.setEnabled(enabled);
            agent.setUpdatedAt(LocalDateTime.now());
            return agentRepository.save(agent);
        }).orElse(null);
    }

    @Override
    public boolean testConnection(Long id) {
        Optional<Agent> agentOpt = agentRepository.findById(id);
        if (agentOpt.isEmpty()) {
            return false;
        }

        Agent agent = agentOpt.get();
        // For now, just check if API key is present
        // In production, this would make a real API call to the provider
        return agent.getApiKey() != null && !agent.getApiKey().isEmpty();
    }
}