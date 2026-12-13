
package com.cybershield.controller;

import com.cybershield.domain.ScamPattern;
import com.cybershield.service.ScamPatternDetectionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class ScamPatternController {

    private final ScamPatternDetectionService detectionService;

    public ScamPatternController(
            ScamPatternDetectionService detectionService) {
        this.detectionService = detectionService;
    }

    @GetMapping("/moderator/emerging-threats")
    public String emergingThreats(Model model) {

        List<ScamPattern> patterns =
                detectionService.detectPatterns();

        model.addAttribute("patterns", patterns);

        model.addAttribute(
                "totalPatterns",
                patterns.size()
        );

        return "emerging-threats";
    }
}
