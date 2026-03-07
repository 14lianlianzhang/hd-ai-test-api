package com.hd.ai.controller;

import com.hd.ai.entity.Agent;
import com.hd.ai.service.AgentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    @Autowired
    private AgentService agentService;

    @GetMapping
    public ResponseEntity<List<Agent>> getAllAgents() {
        return ResponseEntity.ok(agentService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Agent> getAgentById(@PathVariable Long id) {
        Optional<Agent> agent = agentService.findById(id);
        return agent.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Agent> createAgent(@RequestBody Agent agent) {
        Agent created = agentService.save(agent);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Agent> updateAgent(@PathVariable Long id, @RequestBody Agent agent) {
        Agent updated = agentService.update(id, agent);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAgent(@PathVariable Long id) {
        agentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/enabled")
    public ResponseEntity<List<Agent>> getEnabledAgents() {
        return ResponseEntity.ok(agentService.findByEnabled(true));
    }

    @GetMapping("/provider/{provider}")
    public ResponseEntity<List<Agent>> getAgentsByProvider(@PathVariable String provider) {
        return ResponseEntity.ok(agentService.findByProvider(provider));
    }

    @GetMapping("/model/{model}")
    public ResponseEntity<List<Agent>> getAgentsByModel(@PathVariable String model) {
        return ResponseEntity.ok(agentService.findByModel(model));
    }

    @PostMapping("/{id}/test-connection")
    public ResponseEntity<String> testConnection(@PathVariable Long id) {
        boolean success = agentService.testConnection(id);
        if (success) {
            return ResponseEntity.ok("Connection successful");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Connection failed");
        }
    }

    @PostMapping("/{id}/enable")
    public ResponseEntity<Agent> enableAgent(@PathVariable Long id) {
        Agent agent = agentService.setEnabled(id, true);
        if (agent == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(agent);
    }

    @PostMapping("/{id}/disable")
    public ResponseEntity<Agent> disableAgent(@PathVariable Long id) {
        Agent agent = agentService.setEnabled(id, false);
        if (agent == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(agent);
    }
}