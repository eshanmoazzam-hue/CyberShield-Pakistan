
package com.cybershield.service;

import com.cybershield.domain.ThreatAlert;
import com.cybershield.dto.ThreatAlertRequest;
import com.cybershield.repository.ThreatAlertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ThreatAlertService {

    private final ThreatAlertRepository repository;

    public ThreatAlertService(ThreatAlertRepository repository) {
        this.repository = repository;
    }

    public List<ThreatAlert> getAllAlerts() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public List<ThreatAlert> getPublishedAlerts() {
        return repository.findByPublishedTrueOrderByCreatedAtDesc();
    }

    public ThreatAlert createAlert(ThreatAlertRequest request) {
        ThreatAlert alert = new ThreatAlert();
        alert.setTitle(request.getTitle().trim());
        alert.setSummary(request.getSummary().trim());
        alert.setDescription(request.getDescription().trim());
        alert.setRiskLevel(request.getRiskLevel());
        alert.setPreventionTips(request.getPreventionTips().trim());
        alert.setPublished(false);

        return repository.save(alert);
    }

    @Transactional
    public void togglePublication(Long id) {
        ThreatAlert alert = repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Alert not found"));

        alert.setPublished(!alert.isPublished());
    }
}
