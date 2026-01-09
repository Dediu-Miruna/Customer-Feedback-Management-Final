package org.example.customerfeedback.controllers;

import jakarta.validation.Valid;
import org.example.customerfeedback.dto.AgentDTO;
import org.example.customerfeedback.services.AgentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping
    public ResponseEntity<AgentDTO> creeazaAgent(@Valid @RequestBody AgentDTO dto) {
        AgentDTO created = agentService.adaugaAgent(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AgentDTO> getAgent(@PathVariable Long id) {
        return ResponseEntity.ok(agentService.getAgent(id));
    }

    @GetMapping
    public ResponseEntity<List<AgentDTO>> getTotiAgentii() {
        return ResponseEntity.ok(agentService.getTotiAgentii());
    }

    @GetMapping("/activi")
    public ResponseEntity<List<AgentDTO>> getAgentiiActivi() {
        return ResponseEntity.ok(agentService.getAgentiiActivi());
    }

    @PutMapping("/{id}")
    public ResponseEntity<AgentDTO> actualizeazaAgent(
            @PathVariable Long id,
            @Valid @RequestBody AgentDTO dto) {
        return ResponseEntity.ok(agentService.actualizeazaAgent(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> stergeAgent(@PathVariable Long id) {
        agentService.stergeAgent(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/dezactiveaza")
    public ResponseEntity<Void> dezactiveazaAgent(@PathVariable Long id) {
        agentService.dezactiveazaAgent(id);
        return ResponseEntity.noContent().build();
    }
}
