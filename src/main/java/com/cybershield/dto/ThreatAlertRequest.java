
package com.cybershield.dto;

import com.cybershield.domain.AlertRiskLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ThreatAlertRequest {

    @NotBlank
    @Size(max = 150)
    private String title;

    @NotBlank
    @Size(max = 500)
    private String summary;

    @NotBlank
    private String description;

    @NotNull
    private AlertRiskLevel riskLevel;

    @NotBlank
    private String preventionTips;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public AlertRiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(AlertRiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getPreventionTips() {
        return preventionTips;
    }

    public void setPreventionTips(String preventionTips) {
        this.preventionTips = preventionTips;
    }
}
