package org.example.customerfeedback.controllers.web;

import org.example.customerfeedback.enums.TicketStatus;
import org.example.customerfeedback.repository.*;
import org.example.customerfeedback.services.computation.ComputationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final FeedbackRepository feedbackRepository;
    private final TicketRepository ticketRepository;
    private final AgentRepository agentRepository;
    private final ComputationService computationService;

    public DashboardController(FeedbackRepository feedbackRepository,
                               TicketRepository ticketRepository,
                               AgentRepository agentRepository,
                               ComputationService computationService) {
        this.feedbackRepository = feedbackRepository;
        this.ticketRepository = ticketRepository;
        this.agentRepository = agentRepository;
        this.computationService = computationService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        // Statistics
        model.addAttribute("totalFeedbacks", feedbackRepository.count());
        
        List<TicketStatus> activeStatuses = List.of(
            TicketStatus.NOU, TicketStatus.TRIAT, TicketStatus.IN_LUCRU,
            TicketStatus.IN_ASTEPTARE_CLIENT, TicketStatus.ESCALADAT, TicketStatus.REDESCHIS
        );
        long activeTickets = ticketRepository.findByStatusIn(activeStatuses).size();
        model.addAttribute("activeTickets", activeTickets);
        
        long resolvedToday = ticketRepository.findByStatus(TicketStatus.REZOLVAT).size();
        model.addAttribute("resolvedToday", resolvedToday);
        
        long overdueTickets = computationService.getOverdueTickets(ticketRepository.findAll()).size();
        model.addAttribute("overdueTickets", overdueTickets);
        
        model.addAttribute("activeAgents", agentRepository.findByActivTrue().size());
        
        // Recent data
        model.addAttribute("recentTickets", ticketRepository.findAll().stream()
            .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
            .limit(5)
            .toList());
        
        model.addAttribute("recentFeedbacks", feedbackRepository.findAll().stream()
            .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
            .limit(5)
            .toList());
        
        // Distribution
        model.addAttribute("statusDistribution", computationService.distributieStatus(ticketRepository.findAll()));
        
        return "dashboard";
    }
}
