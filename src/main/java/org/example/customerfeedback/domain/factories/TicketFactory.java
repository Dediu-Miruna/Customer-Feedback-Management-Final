package org.example.customerfeedback.domain.factories;

import org.example.customerfeedback.domain.*;
import org.example.customerfeedback.enums.*;

/**
 * Factory pentru crearea ticket-urilor cu toate regulile de business respectate.
 * 
 * Funcții principale:
 * - createTicket() - creează un ticket complet
 * - createTicketFromFeedback() - creează ticket cu prioritate bazată pe feedback
 * - createUrgentTicket() - helper pentru ticket-uri urgente
 * 
 * Validări automate:
 * - Feedback nu este null
 * - Prioritate validă
 */
public class TicketFactory {

    /**
     * Creează un ticket nou cu parametrii specificați.
     */
    public static Ticket createTicket(Feedback feedback, Prioritate prioritate) {
        validateTicketCreation(feedback);

        Ticket ticket = new Ticket();
        ticket.setFeedback(feedback);
        ticket.setStatus(TicketStatus.NOU);
        ticket.setPrioritate(prioritate != null ? prioritate : Prioritate.MEDIE);

        feedback.addTicket(ticket);

        return ticket;
    }

    /**
     * Creează un ticket cu prioritate determinată automat din tipul feedback-ului.
     */
    public static Ticket createTicketFromFeedback(Feedback feedback) {
        validateTicketCreation(feedback);

        Prioritate prioritate = determinePriority(feedback);
        return createTicket(feedback, prioritate);
    }

    /**
     * Creează un ticket urgent (prioritate CRITICĂ).
     */
    public static Ticket createUrgentTicket(Feedback feedback) {
        return createTicket(feedback, Prioritate.CRITICA);
    }

    /**
     * Creează un ticket și îl atribuie direct unui agent.
     */
    public static Ticket createAndAssignTicket(Feedback feedback, Agent agent, Prioritate prioritate) {
        validateTicketCreation(feedback);
        validateAgent(agent);

        Ticket ticket = createTicket(feedback, prioritate);
        ticket.setAtribuitLui(agent);
        ticket.changeStatus(TicketStatus.TRIAT, "system");

        return ticket;
    }

    /**
     * Creează un comentariu pentru un ticket.
     */
    public static Comentariu createComentariu(String autor, String text, boolean isInternal) {
        if (autor == null || autor.isBlank()) {
            throw new IllegalArgumentException("Autorul comentariului este obligatoriu");
        }
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Textul comentariului este obligatoriu");
        }

        return new Comentariu(autor, text, isInternal);
    }

    /**
     * Determină prioritatea bazată pe feedback.
     */
    private static Prioritate determinePriority(Feedback feedback) {
        // 1. Dacă feedback-ul are categorie cu prioritate, o folosim
        if (feedback.getCategorie() != null && 
            feedback.getCategorie().getPrioritateImplicita() != null) {
            return feedback.getCategorie().getPrioritateImplicita();
        }

        // 2. Altfel, folosim prioritatea implicită a tipului de feedback
        if (feedback.getTip() != null) {
            return feedback.getTip().getPrioritateImplicita();
        }

        // 3. Default: MEDIE
        return Prioritate.MEDIE;
    }

    /**
     * Validează parametrii pentru crearea unui ticket.
     */
    private static void validateTicketCreation(Feedback feedback) {
        if (feedback == null) {
            throw new IllegalArgumentException("Feedback-ul nu poate fi null");
        }
        if (feedback.getClient() == null) {
            throw new IllegalArgumentException("Feedback-ul trebuie să aibă un client");
        }
        if (feedback.getCategorie() == null) {
            throw new IllegalArgumentException("Feedback-ul trebuie să aibă o categorie");
        }
    }

    /**
     * Validează agentul pentru atribuire.
     */
    private static void validateAgent(Agent agent) {
        if (agent == null) {
            throw new IllegalArgumentException("Agentul nu poate fi null");
        }
        if (!agent.isActiv()) {
            throw new IllegalStateException("Agentul nu este activ");
        }
        if (!agent.canTakeMoreTickets()) {
            throw new IllegalStateException("Agentul a atins capacitatea maximă de ticket-uri");
        }
    }
}
