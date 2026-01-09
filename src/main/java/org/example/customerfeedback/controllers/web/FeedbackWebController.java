package org.example.customerfeedback.controllers.web;

import org.example.customerfeedback.domain.*;
import org.example.customerfeedback.domain.factories.FeedbackFactory;
import org.example.customerfeedback.domain.factories.TicketFactory;
import org.example.customerfeedback.enums.FeedbackType;
import org.example.customerfeedback.enums.Prioritate;
import org.example.customerfeedback.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/feedbacks")
public class FeedbackWebController {

    private final FeedbackRepository feedbackRepository;
    private final ClientRepository clientRepository;
    private final CategorieRepository categorieRepository;
    private final ProdusRepository produsRepository;
    private final TicketRepository ticketRepository;

    public FeedbackWebController(FeedbackRepository feedbackRepository,
                                 ClientRepository clientRepository,
                                 CategorieRepository categorieRepository,
                                 ProdusRepository produsRepository,
                                 TicketRepository ticketRepository) {
        this.feedbackRepository = feedbackRepository;
        this.clientRepository = clientRepository;
        this.categorieRepository = categorieRepository;
        this.produsRepository = produsRepository;
        this.ticketRepository = ticketRepository;
    }

    @GetMapping
    public String listFeedbacks(Model model,
                                @RequestParam(required = false) FeedbackType tip,
                                @RequestParam(required = false) Long categorieId) {
        List<Feedback> feedbacks;
        
        if (tip != null) {
            feedbacks = feedbackRepository.findByTip(tip);
        } else if (categorieId != null) {
            feedbacks = feedbackRepository.findAll().stream()
                .filter(f -> f.getCategorie() != null && f.getCategorie().getCategorieId().equals(categorieId))
                .toList();
        } else {
            feedbacks = feedbackRepository.findAll();
        }
        
        // Sort by date desc
        feedbacks = feedbacks.stream()
            .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
            .toList();
        
        model.addAttribute("feedbacks", feedbacks);
        model.addAttribute("categories", categorieRepository.findAll());
        model.addAttribute("filterTip", tip);
        model.addAttribute("filterCategorie", categorieId);
        
        return "feedbacks/list";
    }

    @GetMapping("/new")
    public String newFeedbackForm(Model model) {
        model.addAttribute("feedback", new Feedback());
        addFormAttributes(model);
        return "feedbacks/form";
    }

    @GetMapping("/{id}")
    public String viewFeedback(@PathVariable Long id, Model model) {
        Feedback feedback = feedbackRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Feedback nu a fost găsit"));
        model.addAttribute("feedback", feedback);
        return "feedbacks/view";
    }

    @GetMapping("/{id}/edit")
    public String editFeedbackForm(@PathVariable Long id, Model model) {
        Feedback feedback = feedbackRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Feedback nu a fost găsit"));
        model.addAttribute("feedback", feedback);
        addFormAttributes(model);
        return "feedbacks/form";
    }

    @PostMapping
    public String createFeedback(@Valid @ModelAttribute Feedback feedback,
                                 BindingResult result,
                                 @RequestParam(required = false) Long clientId,
                                 @RequestParam(required = false) Long categorieId,
                                 @RequestParam(required = false) Long produsId,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            addFormAttributes(model);
            return "feedbacks/form";
        }

        // Set relationships
        if (clientId != null) {
            clientRepository.findById(clientId).ifPresent(feedback::setClient);
        }
        if (categorieId != null) {
            categorieRepository.findById(categorieId).ifPresent(feedback::setCategorie);
        }
        if (produsId != null) {
            produsRepository.findById(produsId).ifPresent(feedback::setProdus);
        }

        feedbackRepository.save(feedback);
        
        // Auto-create ticket if needed
        if (feedback.needsTicket()) {
            Ticket ticket = TicketFactory.createTicketFromFeedback(feedback);
            ticketRepository.save(ticket);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Feedback creat cu succes! Un ticket a fost creat automat.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage", "Feedback creat cu succes!");
        }
        
        return "redirect:/feedbacks";
    }

    @PostMapping("/{id}")
    public String updateFeedback(@PathVariable Long id,
                                 @Valid @ModelAttribute Feedback feedback,
                                 BindingResult result,
                                 @RequestParam(required = false) Long clientId,
                                 @RequestParam(required = false) Long categorieId,
                                 @RequestParam(required = false) Long produsId,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            addFormAttributes(model);
            return "feedbacks/form";
        }

        Feedback existing = feedbackRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Feedback nu a fost găsit"));
        
        existing.setTitlu(feedback.getTitlu());
        existing.setDescriere(feedback.getDescriere());
        existing.setTip(feedback.getTip());
        existing.setSource(feedback.getSource());
        existing.setSentimentScore(feedback.getSentimentScore());
        existing.updateLastModified();
        
        if (clientId != null) {
            clientRepository.findById(clientId).ifPresent(existing::setClient);
        } else {
            existing.setClient(null);
        }
        if (categorieId != null) {
            categorieRepository.findById(categorieId).ifPresent(existing::setCategorie);
        }
        if (produsId != null) {
            produsRepository.findById(produsId).ifPresent(existing::setProdus);
        } else {
            existing.setProdus(null);
        }

        feedbackRepository.save(existing);
        redirectAttributes.addFlashAttribute("successMessage", "Feedback actualizat cu succes!");
        
        return "redirect:/feedbacks/" + id;
    }

    @GetMapping("/{id}/delete")
    public String deleteFeedback(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        feedbackRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Feedback șters cu succes!");
        return "redirect:/feedbacks";
    }

    @GetMapping("/{id}/create-ticket")
    public String createTicketFromFeedback(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Feedback feedback = feedbackRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Feedback nu a fost găsit"));
        
        Ticket ticket = TicketFactory.createTicketFromFeedback(feedback);
        ticketRepository.save(ticket);
        
        redirectAttributes.addFlashAttribute("successMessage", 
            "Ticket #" + ticket.getTicketId() + " creat cu succes!");
        
        return "redirect:/tickets/" + ticket.getTicketId();
    }

    private void addFormAttributes(Model model) {
        model.addAttribute("clients", clientRepository.findAll());
        model.addAttribute("categories", categorieRepository.findAll());
        model.addAttribute("products", produsRepository.findAll());
    }
}
