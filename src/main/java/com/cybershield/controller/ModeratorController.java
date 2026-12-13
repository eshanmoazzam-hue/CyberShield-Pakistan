
package com.cybershield.controller;

import com.cybershield.domain.Incident;
import com.cybershield.domain.IncidentStatus;
import com.cybershield.repository.IncidentRepository;
import com.cybershield.service.IncidentReviewService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@RequestMapping("/moderator")
public class ModeratorController {

    private final IncidentRepository incidentRepository;
    private final IncidentReviewService incidentReviewService;

    public ModeratorController(
            IncidentRepository incidentRepository,
            IncidentReviewService incidentReviewService) {

        this.incidentRepository = incidentRepository;
        this.incidentReviewService = incidentReviewService;
    }

    @GetMapping("/incidents")
    public String incidentQueue(Model model) {

        model.addAttribute(
                "incidents",
                incidentRepository.findAllByOrderByCreatedAtDesc()
        );

        return "moderator-incidents";
    }

    @GetMapping("/incidents/{id}")
    public String incidentDetails(
            @PathVariable Long id,
            Model model) {

        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Incident not found.")
                );

        model.addAttribute("incident", incident);

        model.addAttribute(
                "history",
                incidentReviewService.getIncidentHistory(id)
        );

        model.addAttribute("statuses", IncidentStatus.values());

        return "moderator-incident-details";
    }

    @PostMapping("/incidents/{id}/status")
    public String updateIncidentStatus(
            @PathVariable Long id,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String reviewNote,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            if (authentication == null) {
                throw new IllegalArgumentException(
                        "Please log in again before updating the incident."
                );
            }

            if (status == null || status.isBlank()) {
                throw new IllegalArgumentException(
                        "Please select a valid incident status."
                );
            }

            IncidentStatus newStatus;

            try {
                newStatus = IncidentStatus.valueOf(
                        status.trim().toUpperCase(Locale.ROOT)
                );
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException(
                        "The selected incident status is invalid."
                );
            }

            incidentReviewService.updateIncidentStatus(
                    id,
                    newStatus,
                    reviewNote,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Incident status updated successfully."
            );

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/moderator/incidents/" + id;
    }
}
