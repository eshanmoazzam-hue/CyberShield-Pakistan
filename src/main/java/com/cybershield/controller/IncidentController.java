
package com.cybershield.controller;

import com.cybershield.domain.Category;
import com.cybershield.dto.IncidentRequest;
import com.cybershield.repository.CategoryRepository;
import com.cybershield.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class IncidentController {

    private final IncidentService incidentService;
    private final CategoryRepository categoryRepository;

    public IncidentController(
            IncidentService incidentService,
            CategoryRepository categoryRepository) {
        this.incidentService = incidentService;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/incidents/new")
    public String showIncidentForm(Model model) {
        model.addAttribute("incidentRequest", new IncidentRequest());
        model.addAttribute("categories",
                categoryRepository.findByActiveTrueOrderByNameAsc());
        return "incident-form";
    }

    @PostMapping("/incidents")
    public String submitIncident(
            @Valid @ModelAttribute("incidentRequest")
            IncidentRequest request,
            BindingResult result,
            Authentication authentication,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("categories",
                    categoryRepository.findByActiveTrueOrderByNameAsc());
            return "incident-form";
        }

        try {
            incidentService.submitIncident(
                    request, authentication.getName());
            return "redirect:/incidents/mine?submitted";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("categories",
                    categoryRepository.findByActiveTrueOrderByNameAsc());
            model.addAttribute("submissionError",
                    exception.getMessage());
            return "incident-form";
        }
    }

    @GetMapping("/incidents/mine")
    public String myIncidents(
            Authentication authentication, Model model) {

        model.addAttribute("incidents",
                incidentService.getReporterIncidents(
                        authentication.getName()));

        return "my-incidents";
    }
}
