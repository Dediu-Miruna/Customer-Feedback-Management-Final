package org.example.customerfeedback.dto;

import org.example.customerfeedback.domain.*;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Convertește între Entity ↔ DTO.
 * 
 * toDTO(): Entity -> DTO (pentru response)
 * toEntity(): DTO -> Entity (pentru request)
 * 
 * Evită duplicarea codului în fiecare controller.
 */
@Component
public class EntityMapper {

    // ==================== AGENT ====================
    
    public AgentDTO toDTO(Agent agent) {
        if (agent == null) return null;
        
        AgentDTO dto = new AgentDTO();
        dto.setAgentId(agent.getAgentId());
        dto.setNume(agent.getNume());
        dto.setEmail(agent.getEmail());
        dto.setDepartament(agent.getDepartament());
        dto.setDataAngajare(agent.getDataAngajare());
        dto.setActiv(agent.isActiv());
        dto.setMaxTickets(agent.getMaxTickets());
        dto.setActiveTicketsCount(agent.getActiveTicketsCount());
        dto.setRataRezolvare(agent.getRataRezolvare());
        
        return dto;
    }
    
    public Agent toEntity(AgentDTO dto) {
        if (dto == null) return null;
        
        Agent agent = new Agent();
        agent.setAgentId(dto.getAgentId());
        agent.setNume(dto.getNume());
        agent.setEmail(dto.getEmail());
        agent.setDepartament(dto.getDepartament());
        agent.setDataAngajare(dto.getDataAngajare());
        agent.setActiv(dto.isActiv());
        if (dto.getMaxTickets() != null) {
            agent.setMaxTickets(dto.getMaxTickets());
        }
        
        return agent;
    }

    // ==================== FEEDBACK ====================
    
    public FeedbackDTO toDTO(Feedback feedback) {
        if (feedback == null) return null;
        
        FeedbackDTO dto = new FeedbackDTO();
        dto.setFeedbackId(feedback.getFeedbackId());
        dto.setTitlu(feedback.getTitlu());
        dto.setDescriere(feedback.getDescriere());
        dto.setSource(feedback.getSource());
        dto.setCreatedAt(feedback.getCreatedAt());
        dto.setUpdatedAt(feedback.getUpdatedAt());
        dto.setTip(feedback.getTip());
        dto.setSentimentScore(feedback.getSentimentScore());
        
        if (feedback.getClient() != null) {
            dto.setClientId(feedback.getClient().getClientId());
            dto.setClientNume(feedback.getClient().getDisplayName());
        }
        
        if (feedback.getCategorie() != null) {
            dto.setCategorieId(feedback.getCategorie().getCategorieId());
            dto.setCategorieNume(feedback.getCategorie().getNume());
        }
        
        if (feedback.getProdus() != null) {
            dto.setProdusId(feedback.getProdus().getProdusId());
            dto.setProdusNume(feedback.getProdus().getFullIdentifier());
        }
        
        dto.setTicketsCount(feedback.getTicketsCount());
        dto.setHasActiveTickets(feedback.hasActiveTickets());
        
        return dto;
    }

    // ==================== TICKET ====================
    
    public TicketDTO toDTO(Ticket ticket) {
        if (ticket == null) return null;
        
        TicketDTO dto = new TicketDTO();
        dto.setTicketId(ticket.getTicketId());
        dto.setStatus(ticket.getStatus());
        dto.setPrioritate(ticket.getPrioritate());
        dto.setCreatedAt(ticket.getCreatedAt());
        dto.setUpdatedAt(ticket.getUpdatedAt());
        dto.setResolvedAt(ticket.getResolvedAt());
        dto.setClosedAt(ticket.getClosedAt());
        dto.setNote(ticket.getNote());
        
        if (ticket.getAtribuitLui() != null) {
            dto.setAgentId(ticket.getAtribuitLui().getAgentId());
            dto.setAgentNume(ticket.getAtribuitLui().getNume());
        }
        
        if (ticket.getFeedback() != null) {
            dto.setFeedbackId(ticket.getFeedback().getFeedbackId());
            dto.setFeedbackTitlu(ticket.getFeedback().getTitlu());
        }
        
        // Informații calculate
        dto.setElapsedHours(ticket.getElapsedHours());
        dto.setIsOverdue(ticket.isOverdue());
        dto.setSlaProgressPercentage(ticket.getSlaProgressPercentage());
        dto.setResolutionTimeHours(ticket.getResolutionTimeHours());
        
        // Comentarii
        if (ticket.getComentarii() != null) {
            dto.setComentarii(
                ticket.getComentarii().stream()
                    .map(this::toDTO)
                    .collect(Collectors.toList())
            );
        }
        
        // Istoric
        if (ticket.getIstorice() != null) {
            dto.setIstorice(
                ticket.getIstorice().stream()
                    .map(this::toDTO)
                    .collect(Collectors.toList())
            );
        }
        
        return dto;
    }
    
    public TicketDTO toDTOSimple(Ticket ticket) {
        if (ticket == null) return null;
        
        TicketDTO dto = new TicketDTO();
        dto.setTicketId(ticket.getTicketId());
        dto.setStatus(ticket.getStatus());
        dto.setPrioritate(ticket.getPrioritate());
        dto.setCreatedAt(ticket.getCreatedAt());
        dto.setUpdatedAt(ticket.getUpdatedAt());
        
        if (ticket.getAtribuitLui() != null) {
            dto.setAgentId(ticket.getAtribuitLui().getAgentId());
            dto.setAgentNume(ticket.getAtribuitLui().getNume());
        }
        
        if (ticket.getFeedback() != null) {
            dto.setFeedbackId(ticket.getFeedback().getFeedbackId());
            dto.setFeedbackTitlu(ticket.getFeedback().getTitlu());
        }
        
        dto.setElapsedHours(ticket.getElapsedHours());
        dto.setIsOverdue(ticket.isOverdue());
        
        return dto;
    }

    // ==================== COMENTARIU ====================
    
    public ComentariuDTO toDTO(Comentariu comentariu) {
        if (comentariu == null) return null;
        
        return new ComentariuDTO(
            comentariu.getComentariuId(),
            comentariu.getAutor(),
            comentariu.getText(),
            comentariu.getCreatedAt(),
            comentariu.getIsInternal()
        );
    }

    // ==================== STATUS ISTORIC ====================
    
    public StatusIstoricDTO toDTO(StatusIstoric istoric) {
        if (istoric == null) return null;
        
        StatusIstoricDTO dto = new StatusIstoricDTO(
            istoric.getIstoricId(),
            istoric.getVechiulStatus(),
            istoric.getNoulStatus(),
            istoric.getModificatDe(),
            istoric.getModificatLa()
        );
        dto.setMotiv(istoric.getMotiv());
        
        return dto;
    }
}
