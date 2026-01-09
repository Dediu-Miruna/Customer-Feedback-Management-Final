package org.example.customerfeedback.services.audit;

import org.example.customerfeedback.domain.StatusIstoric;
import org.example.customerfeedback.domain.Ticket;

import java.util.List;

/**
 * Service pentru gestionarea istoricului modificărilor.
 */
public interface AuditService {
    
    /**
     * Returnează istoricul schimbărilor de status pentru un ticket.
     */
    List<StatusIstoric> getStatusHistory(Ticket ticket);
    
    /**
     * Returnează ultima schimbare de status.
     */
    StatusIstoric getLastStatusChange(Ticket ticket);
    
    /**
     * Numără total schimbări de status.
     */
    int countStatusChanges(Ticket ticket);
    
    /**
     * Generează un raport de audit formatat.
     */
    String generateAuditReport(Ticket ticket);
}
