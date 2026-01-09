package org.example.customerfeedback.controllers.web;

import org.example.customerfeedback.domain.Categorie;
import org.example.customerfeedback.enums.Prioritate;
import org.example.customerfeedback.repository.CategorieRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/categories")
public class CategorieWebController {

    private final CategorieRepository categorieRepository;

    public CategorieWebController(CategorieRepository categorieRepository) {
        this.categorieRepository = categorieRepository;
    }

    @GetMapping
    public String listCategories(Model model) {
        model.addAttribute("categories", categorieRepository.findAll());
        return "categories/list";
    }

    @GetMapping("/new")
    public String newCategorieForm(Model model) {
        Categorie categorie = new Categorie();
        categorie.setActiv(true);
        categorie.setPrioritateImplicita(Prioritate.MEDIE);
        model.addAttribute("categorie", categorie);
        return "categories/form";
    }

    @GetMapping("/{id}/edit")
    public String editCategorieForm(@PathVariable Long id, Model model) {
        Categorie categorie = categorieRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Categorie nu a fost găsită"));
        model.addAttribute("categorie", categorie);
        return "categories/form";
    }

    @PostMapping
    public String createCategorie(@Valid @ModelAttribute Categorie categorie,
                                  BindingResult result,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "categories/form";
        }

        categorieRepository.save(categorie);
        redirectAttributes.addFlashAttribute("successMessage", "Categorie creată cu succes!");
        return "redirect:/categories";
    }

    @PostMapping("/{id}")
    public String updateCategorie(@PathVariable Long id,
                                  @Valid @ModelAttribute Categorie categorie,
                                  BindingResult result,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "categories/form";
        }

        Categorie existing = categorieRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Categorie nu a fost găsită"));

        existing.setNume(categorie.getNume());
        existing.setDescriere(categorie.getDescriere());
        existing.setPrioritateImplicita(categorie.getPrioritateImplicita());
        existing.setActiv(categorie.getActiv());

        categorieRepository.save(existing);
        redirectAttributes.addFlashAttribute("successMessage", "Categorie actualizată cu succes!");
        return "redirect:/categories";
    }

    @GetMapping("/{id}/delete")
    public String deleteCategorie(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        categorieRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Categorie ștearsă cu succes!");
        return "redirect:/categories";
    }
}
