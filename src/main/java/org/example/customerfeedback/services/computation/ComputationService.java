package org.example.customerfeedback.services.computation;

import org.example.customerfeedback.domain.*;
import org.example.customerfeedback.enums.TicketStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Service pentru calcule și agregări pe date.
 */
public interface ComputationService {

    /**
     * Calculează NPS (Net Promoter Score).
     */
    double calculeazaNPS(int promotori, int detractori, int total);

    /**
     * Calculează performanța SLA.
     */
    double calculeazaPerformantaSLA(int ticheteRezolvateLaTimp, int totalTichete);

    /**
     * Calculează procentul de feedback pozitiv.
     */
    double procentPozitiv(int pozitive, int total);

    /**
     * Calculează procentul de feedback negativ.
     */
    double procentNegativ(int negative, int total);

    /**
     * Calculează media scorurilor de sentiment.
     */
    double medieSentiment(List<Feedback> feedbacks);

    /**
     * Calculează timpul mediu de rezolvare în ore.
     */
    double timpMediuRezolvare(List<Ticket> tickets);

    /**
     * Calculează distribuția ticket-urilor pe status.
     */
    Map<TicketStatus, Long> distributieStatus(List<Ticket> tickets);

    /**
     * Calculează rata de utilizare a unui agent.
     */
    double rataUtilizareAgent(Agent agent);

    /**
     * Găsește ticket-uri depășite (overdue).
     */
    List<Ticket> getOverdueTickets(List<Ticket> tickets);

    /**
     * Calculează KPI-uri pentru o perioadă.
     */
    Map<String, Object> calculateKPIs(List<Ticket> tickets, List<Feedback> feedbacks);
}
