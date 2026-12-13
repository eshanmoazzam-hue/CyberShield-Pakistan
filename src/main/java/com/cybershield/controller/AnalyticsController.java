
package com.cybershield.controller;

import com.cybershield.service.AnalyticsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    // Regional analytics dashboard
    @GetMapping("/moderator/analytics")
    public String analytics(Model model) {

        model.addAttribute("provinceStats",
                analyticsService.getProvinceStatistics());

        model.addAttribute("cityStats",
                analyticsService.getCityStatistics());

        model.addAttribute("categoryStats",
                analyticsService.getCategoryStatistics());

        model.addAttribute("monthlyStats",
                analyticsService.getMonthlyStatistics());

        return "analytics";
    }

    // Pakistan cyber threat map
    @GetMapping("/moderator/threat-map")
    public String threatMap(Model model) {

        model.addAttribute("provinceStats",
                analyticsService.getProvinceStatistics());

        return "threat-map";
    }

    // Load top five cities when a province is clicked
    @GetMapping("/moderator/threat-map/cities")
    @ResponseBody
    public List<Object[]> getProvinceCities(
            @RequestParam String province) {

        String normalizedProvince = province.trim()
                .toLowerCase()
                .replace("-", " ")
                .replaceAll("\\s+", " ");

        switch (normalizedProvince) {

            case "sind":
                normalizedProvince = "Sindh";
                break;

            case "azad kashmir":
            case "kashmir":
            case "ajk":
                normalizedProvince = "Azad Jammu and Kashmir";
                break;

            case "islamabad":
            case "federal capital":
                normalizedProvince = "Islamabad Capital Territory";
                break;

            case "gilgit baltistan":
            case "northern areas":
                normalizedProvince = "Gilgit-Baltistan";
                break;

            case "kpk":
            case "north west frontier province":
                normalizedProvince = "Khyber Pakhtunkhwa";
                break;

            case "punjab":
                normalizedProvince = "Punjab";
                break;

            case "balochistan":
                normalizedProvince = "Balochistan";
                break;

            default:
                normalizedProvince = province.trim();
        }

        return analyticsService.getTopCitiesByProvince(
                normalizedProvince);
    }
}
