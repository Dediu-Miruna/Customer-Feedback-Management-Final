package org.example.customerfeedback.services.computation;

import org.example.customerfeedback.domain.*;
import org.example.customerfeedback.enums.TicketStatus;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Calculează metrici și agregate pe date.
 */
@Service
public class ComputationServiceImpl implements ComputationService {

    @Override
    public double calculeazaNPS(int promotori, int detractori, int total) {
        if (total == 0) return 0;
        double procentPromotori = (double) promotori / total * 100;
        double procentDetractori = (double) detractori / total * 100;
        return procentPromotori - procentDetractori;
    }

    @Override
    public double calculeazaPerformantaSLA(int ticheteRezolvateLaTimp, int totalTichete) {
        if (totalTichete == 0) return 0;
        return (double) ticheteRezolvateLaTimp / totalTichete * 100;
    }

    @Override
    public double procentPozitiv(int pozitive, int total) {
        if (total == 0) return 0;
        return (double) pozitive / total * 100;
    }

    @Override
    public double procentNegativ(int negative, int total) {
        if (total == 0) return 0;
        return (double) negative / total * 100;
    }

    @Override
    public double medieSentiment(List<Feedback> feedbacks) {
        if (feedbacks == null || feedbacks.isEmpty()) return 0;
        
        return feedbacks.stream()
                .filter(f -> f.getSentimentScore() != null)
                .mapToInt(Feedback::getSentimentScore)
                .average()
                .orElse(0);
    }

    @Override
    public double timpMediuRezolvare(List<Ticket> tickets) {
        if (tickets == null || tickets.isEmpty()) return 0;
        
        return tickets.stream()
                .filter(t -> t.getResolutionTimeHours() != null)
                .mapToLong(Ticket::getResolutionTimeHours)
                .average()
                .orElse(0);
    }

    @Override
    public Map<TicketStatus, Long> distributieStatus(List<Ticket> tickets) {
        if (tickets == null || tickets.isEmpty()) {
            return Collections.emptyMap();
        }
        
        return tickets.stream()
                .filter(t -> t.getStatus() != null)
                .collect(Collectors.groupingBy(
                        Ticket::getStatus,
                        Collectors.counting()
                ));
    }

    @Override
    public double rataUtilizareAgent(Agent agent) {
        if (agent == null || agent.getMaxTickets() == null || agent.getMaxTickets() == 0) {
            return 0;
        }
        return (agent.getActiveTicketsCount() * 100.0) / agent.getMaxTickets();
    }

    @Override
    public List<Ticket> getOverdueTickets(List<Ticket> tickets) {
        if (tickets == null) return List.of();
        
        return tickets.stream()
                .filter(Ticket::isOverdue)
                .sorted(Comparator.comparing(Ticket::getCreatedAt))
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> calculateKPIs(List<Ticket> tickets, List<Feedback> feedbacks) {
        Map<String, Object> kpis = new HashMap<>();
        
        // Ticket KPIs
        if (tickets != null && !tickets.isEmpty()) {
            long total = tickets.size();
            long rezolvate = tickets.stream()
                    .filter(t -> t.getStatus() == TicketStatus.REZOLVAT || 
                                 t.getStatus() == TicketStatus.INCHIS)
                    .count();
            long depășite = getOverdueTickets(tickets).size();
            long rezolvateLaTimp = tickets.stream()
                    .filter(t -> t.getStatus().isTerminalStatus() && !t.isOverdue())
                    .count();
            
            kpis.put("totalTickets", total);
            kpis.put("ticketsRezolvate", rezolvate);
            kpis.put("ticketsDepășite", depășite);
            kpis.put("rataRezolvare", total > 0 ? (rezolvate * 100.0 / total) : 0);
            kpis.put("performantaSLA", total > 0 ? (rezolvateLaTimp * 100.0 / total) : 0);
            kpis.put("timpMediuRezolvare", timpMediuRezolvare(tickets));
            kpis.put("distributieStatus", distributieStatus(tickets));
        }
        
        // Feedback KPIs
        if (feedbacks != null && !feedbacks.isEmpty()) {
            long totalFeedback = feedbacks.size();
            long pozitive = feedbacks.stream()
                    .filter(f -> f.getSentimentScore() != null && f.getSentimentScore() >= 60)
                    .count();
            long negative = feedbacks.stream()
                    .filter(f -> f.getSentimentScore() != null && f.getSentimentScore() < 40)
                    .count();
            
            kpis.put("totalFeedback", totalFeedback);
            kpis.put("feedbackPozitiv", pozitive);
            kpis.put("feedbackNegativ", negative);
            kpis.put("medieSentiment", medieSentiment(feedbacks));
            kpis.put("procentPozitiv", procentPozitiv((int) pozitive, (int) totalFeedback));
            kpis.put("procentNegativ", procentNegativ((int) negative, (int) totalFeedback));
        }
        
        return kpis;
    }
}
