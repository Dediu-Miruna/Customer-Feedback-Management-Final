package org.example.customerfeedback.controllers.web;

import org.example.customerfeedback.domain.Agent;
import org.example.customerfeedback.repository.AgentRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/agents")
public class AgentWebController {

    private final AgentRepository agentRepository;

    public AgentWebController(AgentRepository agentRepository) {
        this.agentRepository = agentRepository;
    }

    @GetMapping
    public String listAgents(Model model) {
        model.addAttribute("agents", agentRepository.findAll());
        return "agents/list";
    }

    @GetMapping("/new")
    public String newAgentForm(Model model) {
        Agent agent = new Agent();
        agent.setActiv(true);
        agent.setMaxTickets(10);
        model.addAttribute("agent", agent);
        return "agents/form";
    }

    @GetMapping("/{id}")
    public String viewAgent(@PathVariable Long id, Model model) {
        Agent agent = agentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Agent nu a fost găsit"));
        model.addAttribute("agent", agent);
        return "agents/list"; // Could create a dedicated view page
    }

    @GetMapping("/{id}/edit")
    public String editAgentForm(@PathVariable Long id, Model model) {
        Agent agent = agentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Agent nu a fost găsit"));
        model.addAttribute("agent", agent);
        return "agents/form";
    }

    @PostMapping
    public String createAgent(@Valid @ModelAttribute Agent agent,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "agents/form";
        }
        
        // Check email uniqueness
        if (agentRepository.findByEmail(agent.getEmail()).isPresent()) {
            result.rejectValue("email", "duplicate", "Acest email este deja folosit");
            return "agents/form";
        }

        agentRepository.save(agent);
        redirectAttributes.addFlashAttribute("successMessage", "Agent creat cu succes!");
        
        return "redirect:/agents";
    }

    @PostMapping("/{id}")
    public String updateAgent(@PathVariable Long id,
                              @Valid @ModelAttribute Agent agent,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "agents/form";
        }

        Agent existing = agentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Agent nu a fost găsit"));
        
        // Check email uniqueness (excluding current agent)
        agentRepository.findByEmail(agent.getEmail()).ifPresent(found -> {
            if (!found.getAgentId().equals(id)) {
                result.rejectValue("email", "duplicate", "Acest email este deja folosit");
            }
        });
        
        if (result.hasErrors()) {
            return "agents/form";
        }
        
        existing.setNume(agent.getNume());
        existing.setEmail(agent.getEmail());
        existing.setDepartament(agent.getDepartament());
        existing.setMaxTickets(agent.getMaxTickets());
        existing.setDataAngajare(agent.getDataAngajare());
        existing.setActiv(agent.isActiv());

        agentRepository.save(existing);
        redirectAttributes.addFlashAttribute("successMessage", "Agent actualizat cu succes!");
        
        return "redirect:/agents";
    }

    @GetMapping("/{id}/delete")
    public String deleteAgent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Agent agent = agentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Agent nu a fost găsit"));
        
        if (agent.getActiveTicketsCount() > 0) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Nu se poate șterge agentul - are tickete active atribuite!");
            return "redirect:/agents";
        }
        
        agentRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Agent șters cu succes!");
        return "redirect:/agents";
    }

    @GetMapping("/{id}/deactivate")
    public String deactivateAgent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Agent agent = agentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Agent nu a fost găsit"));
        
        agent.setActiv(false);
        agentRepository.save(agent);
        
        redirectAttributes.addFlashAttribute("successMessage", "Agent dezactivat cu succes!");
        return "redirect:/agents";
    }
}
