
package com.cybershield.controller;

import com.cybershield.domain.AlertRiskLevel;
import com.cybershield.dto.ThreatAlertRequest;
import com.cybershield.service.ThreatAlertService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class ThreatAlertController {

    private final ThreatAlertService alertService;

    public ThreatAlertController(ThreatAlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping("/moderator/alerts")
    public String manageAlerts(Model model) {
        model.addAttribute("alerts", alertService.getAllAlerts());
        return "moderator-alerts";
    }

    @GetMapping("/moderator/alerts/new")
    public String newAlert(Model model) {
        model.addAttribute("alertRequest", new ThreatAlertRequest());
        model.addAttribute("riskLevels", AlertRiskLevel.values());
        return "alert-form";
    }

    @PostMapping("/moderator/alerts")
    public String createAlert(
            @Valid @ModelAttribute("alertRequest")
            ThreatAlertRequest request,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("riskLevels", AlertRiskLevel.values());
            return "alert-form";
        }

        alertService.createAlert(request);
        return "redirect:/moderator/alerts?created";
    }

    @PostMapping("/moderator/alerts/{id}/toggle")
    public String togglePublication(@PathVariable Long id) {
        alertService.togglePublication(id);
        return "redirect:/moderator/alerts?updated";
    }

    @GetMapping("/alerts")
    public String publicAlerts(Model model) {
        model.addAttribute("alerts", alertService.getPublishedAlerts());
        return "public-alerts";
    }
}
