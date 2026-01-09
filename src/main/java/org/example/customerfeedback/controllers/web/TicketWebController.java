package org.example.customerfeedback.controllers.web;

import org.example.customerfeedback.domain.*;
import org.example.customerfeedback.domain.factories.TicketFactory;
import org.example.customerfeedback.enums.Prioritate;
import org.example.customerfeedback.enums.TicketStatus;
import org.example.customerfeedback.repository.*;
import org.example.customerfeedback.services.workflow.WorkflowService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/tickets")
public class TicketWebController {

    private final TicketRepository ticketRepository;
    private final AgentRepository agentRepository;
    private final ComentariuRepository comentariuRepository;
    private final WorkflowService workflowService;

    public TicketWebController(TicketRepository ticketRepository,
                               AgentRepository agentRepository,
                               ComentariuRepository comentariuRepository,
                               WorkflowService workflowService) {
        this.ticketRepository = ticketRepository;
        this.agentRepository = agentRepository;
        this.comentariuRepository = comentariuRepository;
        this.workflowService = workflowService;
    }

    @GetMapping
    public String listTickets(Model model,
                              @RequestParam(required = false) TicketStatus status,
                              @RequestParam(required = false) Prioritate prioritate,
                              @RequestParam(required = false) Long agentId) {
        List<Ticket> tickets;
        
        if (status != null) {
            tickets = ticketRepository.findByStatus(status);
        } else if (prioritate != null) {
            tickets = ticketRepository.findByPrioritate(prioritate);
        } else if (agentId != null) {
            if (agentId == -1) {
                tickets = ticketRepository.findUnassignedByStatus(TicketStatus.TRIAT);
            } else {
                tickets = ticketRepository.findByAtribuitLuiAgentId(agentId);
            }
        } else {
            tickets = ticketRepository.findAll();
        }
        
        // Sort by date desc
        tickets = tickets.stream()
            .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
            .toList();
        
        // Stats
        List<TicketStatus> activeStatuses = List.of(
            TicketStatus.NOU, TicketStatus.TRIAT, TicketStatus.IN_LUCRU,
            TicketStatus.IN_ASTEPTARE_CLIENT, TicketStatus.ESCALADAT, TicketStatus.REDESCHIS
        );
        
        model.addAttribute("tickets", tickets);
        model.addAttribute("agents", agentRepository.findAll());
        model.addAttribute("filterStatus", status);
        model.addAttribute("filterPrioritate", prioritate);
        model.addAttribute("filterAgent", agentId);
        
        model.addAttribute("ticketsInProgress", ticketRepository.findByStatus(TicketStatus.IN_LUCRU).size());
        model.addAttribute("ticketsResolved", ticketRepository.findByStatus(TicketStatus.REZOLVAT).size());
        model.addAttribute("ticketsOverdue", tickets.stream().filter(Ticket::isOverdue).count());
        
        return "tickets/list";
    }

    @GetMapping("/{id}")
    public String viewTicket(@PathVariable Long id, Model model) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Ticket nu a fost găsit"));
        model.addAttribute("ticket", ticket);
        return "tickets/view";
    }

    @GetMapping("/{id}/triaza")
    public String triazaTicket(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Ticket nu a fost găsit"));
        
        try {
            workflowService.triazaTicket(ticket, "Agent Web");
            redirectAttributes.addFlashAttribute("successMessage", "Ticket triat cu succes!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/tickets/" + id;
    }

    @GetMapping("/{id}/assign")
    public String showAssignForm(@PathVariable Long id, Model model) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Ticket nu a fost găsit"));
        
        List<Agent> availableAgents = agentRepository.findByActivTrue().stream()
            .filter(Agent::canTakeMoreTickets)
            .toList();
        
        model.addAttribute("ticket", ticket);
        model.addAttribute("availableAgents", availableAgents);
        
        return "tickets/assign";
    }

    @PostMapping("/{id}/assign")
    public String assignTicket(@PathVariable Long id,
                               @RequestParam Long agentId,
                               RedirectAttributes redirectAttributes) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Ticket nu a fost găsit"));
        Agent agent = agentRepository.findById(agentId)
            .orElseThrow(() -> new RuntimeException("Agent nu a fost găsit"));
        
        try {
            // First triage if needed
            if (ticket.getStatus() == TicketStatus.NOU) {
                workflowService.triazaTicket(ticket, "System");
            }
            workflowService.atribuieTicket(ticket, agent, "Agent Web");
            redirectAttributes.addFlashAttribute("successMessage", 
                "Ticket atribuit lui " + agent.getNume() + " cu succes!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/tickets/" + id;
    }

    @GetMapping("/{id}/resolve")
    public String resolveTicket(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Ticket nu a fost găsit"));
        
        try {
            workflowService.marcheazaRezolvat(ticket, "Agent Web");
            redirectAttributes.addFlashAttribute("successMessage", "Ticket marcat ca rezolvat!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/tickets/" + id;
    }

    @GetMapping("/{id}/close")
    public String closeTicket(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Ticket nu a fost găsit"));
        
        try {
            workflowService.inchideTicket(ticket, "Agent Web");
            redirectAttributes.addFlashAttribute("successMessage", "Ticket închis cu succes!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/tickets/" + id;
    }

    @GetMapping("/{id}/escalate")
    public String escalateTicket(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Ticket nu a fost găsit"));
        
        try {
            workflowService.escaladeazaTicket(ticket, "Escalare din interfața web", "Agent Web");
            redirectAttributes.addFlashAttribute("successMessage", "Ticket escaladat cu succes!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/tickets/" + id;
    }

    @GetMapping("/{id}/reopen")
    public String reopenTicket(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Ticket nu a fost găsit"));
        
        try {
            workflowService.redeschideTicket(ticket, "Redeschidere din interfața web", "Agent Web");
            redirectAttributes.addFlashAttribute("successMessage", "Ticket redeschis cu succes!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/{id}/comments")
    public String addComment(@PathVariable Long id,
                             @RequestParam String text,
                             @RequestParam(required = false, defaultValue = "false") boolean isInternal,
                             RedirectAttributes redirectAttributes) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Ticket nu a fost găsit"));
        
        Comentariu comentariu = TicketFactory.createComentariu("Agent Web", text, isInternal);
        comentariu.setTicket(ticket);
        comentariuRepository.save(comentariu);
        
        redirectAttributes.addFlashAttribute("successMessage", "Comentariu adăugat cu succes!");
        
        return "redirect:/tickets/" + id;
    }
}
