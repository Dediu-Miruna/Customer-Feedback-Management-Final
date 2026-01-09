package org.example.customerfeedback.controllers.web;

import org.example.customerfeedback.domain.Client;
import org.example.customerfeedback.repository.ClientRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/clients")
public class ClientWebController {

    private final ClientRepository clientRepository;

    public ClientWebController(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @GetMapping
    public String listClients(Model model) {
        model.addAttribute("clients", clientRepository.findAll());
        return "clients/list";
    }

    @GetMapping("/new")
    public String newClientForm(Model model) {
        Client client = new Client();
        client.setActiv(true);
        model.addAttribute("client", client);
        return "clients/form";
    }

    @GetMapping("/{id}/edit")
    public String editClientForm(@PathVariable Long id, Model model) {
        Client client = clientRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Client nu a fost găsit"));
        model.addAttribute("client", client);
        return "clients/form";
    }

    @PostMapping
    public String createClient(@Valid @ModelAttribute Client client,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "clients/form";
        }

        clientRepository.save(client);
        redirectAttributes.addFlashAttribute("successMessage", "Client creat cu succes!");
        return "redirect:/clients";
    }

    @PostMapping("/{id}")
    public String updateClient(@PathVariable Long id,
                               @Valid @ModelAttribute Client client,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "clients/form";
        }

        Client existing = clientRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Client nu a fost găsit"));

        existing.setNume(client.getNume());
        existing.setEmail(client.getEmail());
        existing.setTelefon(client.getTelefon());
        existing.setAnonim(client.isAnonim());
        existing.setActiv(client.getActiv());

        clientRepository.save(existing);
        redirectAttributes.addFlashAttribute("successMessage", "Client actualizat cu succes!");
        return "redirect:/clients";
    }

    @GetMapping("/{id}/delete")
    public String deleteClient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        clientRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Client șters cu succes!");
        return "redirect:/clients";
    }
}
