package org.example.customerfeedback.services.workflow;

import org.example.customerfeedback.domain.Agent;
import org.example.customerfeedback.domain.Ticket;
import org.example.customerfeedback.enums.TicketStatus;
import org.example.customerfeedback.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestionează tranzițiile de status (state machine).
 * 
 * Tranziții permise:
 * - NOU → TRIAT, ESCALADAT
 * - TRIAT → IN_LUCRU, ESCALADAT
 * - IN_LUCRU → IN_ASTEPTARE_CLIENT, REZOLVAT, ESCALADAT
 * - IN_ASTEPTARE_CLIENT → IN_LUCRU, INCHIS
 * - ESCALADAT → IN_LUCRU, REZOLVAT
 * - REZOLVAT → INCHIS, REDESCHIS
 * - INCHIS → REDESCHIS
 * - REDESCHIS → TRIAT, IN_LUCRU
 */
@Service
@Transactional
public class WorkflowServiceImpl implements WorkflowService {

    private final TicketRepository ticketRepository;

    public WorkflowServiceImpl(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Override
    public void triazaTicket(Ticket ticket, String triatDe) {
        validateTransition(ticket, TicketStatus.TRIAT);
        ticket.changeStatus(TicketStatus.TRIAT, triatDe);
        ticketRepository.save(ticket);
    }

    @Override
    public void atribuieTicket(Ticket ticket, Agent agent, String atribuitDe) {
        validateTransition(ticket, TicketStatus.IN_LUCRU);
        validateAgent(agent);
        
        ticket.setAtribuitLui(agent);
        ticket.changeStatus(TicketStatus.IN_LUCRU, atribuitDe);
        ticketRepository.save(ticket);
    }

    @Override
    public void puneInAsteptare(Ticket ticket, String pusInAsteptareDe) {
        validateTransition(ticket, TicketStatus.IN_ASTEPTARE_CLIENT);
        ticket.changeStatus(TicketStatus.IN_ASTEPTARE_CLIENT, pusInAsteptareDe);
        ticketRepository.save(ticket);
    }

    @Override
    public void escaladeazaTicket(Ticket ticket, String motiv, String escaladatDe) {
        validateTransition(ticket, TicketStatus.ESCALADAT);
        ticket.changeStatus(TicketStatus.ESCALADAT, escaladatDe);
        
        // Adaugă motivul în istoric
        if (motiv != null && !ticket.getIstorice().isEmpty()) {
            ticket.getIstorice().get(ticket.getIstorice().size() - 1).setMotiv(motiv);
        }
        
        ticketRepository.save(ticket);
    }

    @Override
    public void marcheazaRezolvat(Ticket ticket, String rezolvatDe) {
        validateTransition(ticket, TicketStatus.REZOLVAT);
        ticket.changeStatus(TicketStatus.REZOLVAT, rezolvatDe);
        ticketRepository.save(ticket);
    }

    @Override
    public void inchideTicket(Ticket ticket, String inchisDe) {
        validateTransition(ticket, TicketStatus.INCHIS);
        ticket.changeStatus(TicketStatus.INCHIS, inchisDe);
        ticketRepository.save(ticket);
    }

    @Override
    public void redeschideTicket(Ticket ticket, String motiv, String redeschisDe) {
        validateTransition(ticket, TicketStatus.REDESCHIS);
        ticket.changeStatus(TicketStatus.REDESCHIS, redeschisDe);
        
        if (motiv != null && !ticket.getIstorice().isEmpty()) {
            ticket.getIstorice().get(ticket.getIstorice().size() - 1).setMotiv(motiv);
        }
        
        ticketRepository.save(ticket);
    }

    @Override
    public boolean canTransitionTo(Ticket ticket, TicketStatus newStatus) {
        if (ticket == null || ticket.getStatus() == null || newStatus == null) {
            return false;
        }

        TicketStatus current = ticket.getStatus();

        return switch (current) {
            case NOU -> newStatus == TicketStatus.TRIAT || 
                        newStatus == TicketStatus.ESCALADAT;
                        
            case TRIAT -> newStatus == TicketStatus.IN_LUCRU || 
                          newStatus == TicketStatus.ESCALADAT;
                          
            case IN_LUCRU -> newStatus == TicketStatus.IN_ASTEPTARE_CLIENT || 
                             newStatus == TicketStatus.REZOLVAT || 
                             newStatus == TicketStatus.ESCALADAT;
                             
            case IN_ASTEPTARE_CLIENT -> newStatus == TicketStatus.IN_LUCRU || 
                                        newStatus == TicketStatus.INCHIS;
                                        
            case ESCALADAT -> newStatus == TicketStatus.IN_LUCRU || 
                              newStatus == TicketStatus.REZOLVAT;
                              
            case REZOLVAT -> newStatus == TicketStatus.INCHIS || 
                             newStatus == TicketStatus.REDESCHIS;
                             
            case INCHIS -> newStatus == TicketStatus.REDESCHIS;
            
            case REDESCHIS -> newStatus == TicketStatus.TRIAT || 
                              newStatus == TicketStatus.IN_LUCRU;
        };
    }

    private void validateTransition(Ticket ticket, TicketStatus newStatus) {
        if (!canTransitionTo(ticket, newStatus)) {
            throw new IllegalStateException(
                String.format("Nu se poate tranziționa de la %s la %s",
                    ticket.getStatus(), newStatus)
            );
        }
    }

    private void validateAgent(Agent agent) {
        if (agent == null) {
            throw new IllegalArgumentException("Agentul nu poate fi null");
        }
        if (!agent.isActiv()) {
            throw new IllegalStateException("Agentul nu este activ");
        }
        if (!agent.canTakeMoreTickets()) {
            throw new IllegalStateException("Agentul a atins capacitatea maximă");
        }
    }
}
