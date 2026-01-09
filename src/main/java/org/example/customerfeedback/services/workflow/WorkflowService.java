package org.example.customerfeedback.services.workflow;

import org.example.customerfeedback.domain.Agent;
import org.example.customerfeedback.domain.Ticket;
import org.example.customerfeedback.enums.TicketStatus;

/**
 * Service pentru gestionarea tranzițiilor de status (state machine).
 */
public interface WorkflowService {
    
    /**
     * Triază un ticket (NOU → TRIAT).
     */
    void triazaTicket(Ticket ticket, String triatDe);
    
    /**
     * Atribuie un ticket unui agent (TRIAT → IN_LUCRU).
     */
    void atribuieTicket(Ticket ticket, Agent agent, String atribuitDe);
    
    /**
     * Pune ticket-ul în așteptare client.
     */
    void puneInAsteptare(Ticket ticket, String pusInAsteptareDe);
    
    /**
     * Escaladează un ticket.
     */
    void escaladeazaTicket(Ticket ticket, String motiv, String escaladatDe);
    
    /**
     * Marchează ticket-ul ca rezolvat.
     */
    void marcheazaRezolvat(Ticket ticket, String rezolvatDe);
    
    /**
     * Închide un ticket.
     */
    void inchideTicket(Ticket ticket, String inchisDe);
    
    /**
     * Redeschide un ticket.
     */
    void redeschideTicket(Ticket ticket, String motiv, String redeschisDe);
    
    /**
     * Verifică dacă o tranziție este permisă.
     */
    boolean canTransitionTo(Ticket ticket, TicketStatus newStatus);
}
