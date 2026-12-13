
package com.cybershield.service;

import com.cybershield.domain.*;
import com.cybershield.dto.IncidentRequest;
import com.cybershield.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public IncidentService(
            IncidentRepository incidentRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository) {
        this.incidentRepository = incidentRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Incident submitIncident(IncidentRequest request, String email) {

        User reporter = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Reporter not found"));

        if (reporter.getRole() != Role.REPORTER) {
            throw new IllegalArgumentException("Only reporters can submit incidents");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .filter(Category::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Invalid category"));

        Incident incident = new Incident();

        incident.setReferenceCode(generateReferenceCode());
        incident.setTitle(request.getTitle().trim());
        incident.setDescription(request.getDescription().trim());
        incident.setIncidentDate(request.getIncidentDate());
        incident.setAffectedPlatform(clean(request.getAffectedPlatform()));
        incident.setEvidenceUrl(clean(request.getEvidenceUrl()));

        incident.setProvince(clean(request.getProvince()));
        incident.setCity(clean(request.getCity()));

        incident.setStatus(IncidentStatus.SUBMITTED);
        incident.setReporter(reporter);
        incident.setCategory(category);

        return incidentRepository.save(incident);
    }

    public List<Incident> getReporterIncidents(String email) {
        return incidentRepository.findByReporterEmailOrderByCreatedAtDesc(email);
    }

    private String generateReferenceCode() {
        String code;

        do {
            code = "CSP-" + UUID.randomUUID()
                    .toString().substring(0, 8).toUpperCase();
        } while (incidentRepository.existsByReferenceCode(code));

        return code;
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
