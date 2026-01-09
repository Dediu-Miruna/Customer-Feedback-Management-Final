package org.example.customerfeedback.services;

import org.example.customerfeedback.domain.Agent;
import org.example.customerfeedback.dto.AgentDTO;
import org.example.customerfeedback.dto.EntityMapper;
import org.example.customerfeedback.repository.AgentRepository;
import org.example.customerfeedback.services.validation.ValidationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AgentService {

    private final AgentRepository agentRepository;
    private final EntityMapper mapper;
    private final ValidationService validationService;

    public AgentService(AgentRepository agentRepository, 
                        EntityMapper mapper,
                        ValidationService validationService) {
        this.agentRepository = agentRepository;
        this.mapper = mapper;
        this.validationService = validationService;
    }

    public AgentDTO adaugaAgent(AgentDTO dto) {
        Agent agent = mapper.toEntity(dto);
        
        if (!validationService.isValid(agent)) {
            throw new IllegalArgumentException(validationService.getValidationErrors(agent));
        }
        
        if (agentRepository.existsByEmail(agent.getEmail())) {
            throw new IllegalArgumentException("Există deja un agent cu acest email");
        }
        
        Agent saved = agentRepository.save(agent);
        return mapper.toDTO(saved);
    }

    @Transactional(readOnly = true)
    public AgentDTO getAgent(Long id) {
        return agentRepository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new RuntimeException("Agentul nu a fost găsit: " + id));
    }

    @Transactional(readOnly = true)
    public List<AgentDTO> getTotiAgentii() {
        return agentRepository.findAll().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AgentDTO> getAgentiiActivi() {
        return agentRepository.findByActivTrue().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    public AgentDTO actualizeazaAgent(Long id, AgentDTO dto) {
        Agent agent = agentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agentul nu există: " + id));

        agent.setNume(dto.getNume());
        agent.setEmail(dto.getEmail());
        agent.setDepartament(dto.getDepartament());
        agent.setDataAngajare(dto.getDataAngajare());
        agent.setActiv(dto.isActiv());
        if (dto.getMaxTickets() != null) {
            agent.setMaxTickets(dto.getMaxTickets());
        }

        if (!validationService.isValid(agent)) {
            throw new IllegalArgumentException(validationService.getValidationErrors(agent));
        }

        return mapper.toDTO(agentRepository.save(agent));
    }

    public void stergeAgent(Long id) {
        if (!agentRepository.existsById(id)) {
            throw new RuntimeException("Agentul nu există: " + id);
        }
        agentRepository.deleteById(id);
    }

    public void dezactiveazaAgent(Long id) {
        Agent agent = agentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agentul nu există: " + id));
        agent.setActiv(false);
        agentRepository.save(agent);
    }
}
