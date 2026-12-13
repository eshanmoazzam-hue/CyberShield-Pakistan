
package com.cybershield.service;

import com.cybershield.domain.Incident;
import com.cybershield.domain.IncidentStatus;
import com.cybershield.domain.IncidentStatusHistory;
import com.cybershield.domain.Role;
import com.cybershield.domain.User;
import com.cybershield.repository.IncidentRepository;
import com.cybershield.repository.IncidentStatusHistoryRepository;
import com.cybershield.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class IncidentReviewService {

    private final IncidentRepository incidentRepository;
    private final IncidentStatusHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public IncidentReviewService(
            IncidentRepository incidentRepository,
            IncidentStatusHistoryRepository historyRepository,
            UserRepository userRepository,
            NotificationService notificationService) {

        this.incidentRepository = incidentRepository;
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public void updateIncidentStatus(
            Long incidentId,
            IncidentStatus newStatus,
            String reviewNote,
            String moderatorEmail) {

        // Validate request data
        if (incidentId == null) {
            throw new IllegalArgumentException("Invalid incident ID.");
        }

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Please select a valid incident status.");
        }

        if (moderatorEmail == null || moderatorEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Moderator authentication is required.");
        }

        if (reviewNote != null && reviewNote.length() > 2000) {
            throw new IllegalArgumentException(
                    "Review note cannot exceed 2000 characters.");
        }

        // Retrieve incident
        Incident incident = incidentRepository.findById(incidentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Incident not found."));

        // Retrieve authenticated moderator
        String normalizedEmail = moderatorEmail.trim()
                .toLowerCase(Locale.ROOT);

        User moderator = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Moderator not found."));

        // Verify moderator authorization
        if (moderator.getRole() != Role.MODERATOR
                || !moderator.isEnabled()) {

            throw new IllegalArgumentException(
                    "Only enabled moderators can update incident status.");
        }

        IncidentStatus previousStatus = incident.getStatus();

        if (previousStatus == null) {
            throw new IllegalStateException(
                    "Incident has no existing review status.");
        }

        // Prevent unnecessary status updates
        if (previousStatus == newStatus) {
            throw new IllegalArgumentException(
                    "Incident already has this status.");
        }

        // Create status history record
        IncidentStatusHistory history = new IncidentStatusHistory();

        history.setIncident(incident);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setModerator(moderator);
        history.setReviewNote(clean(reviewNote));

        // Update incident status
        incident.setStatus(newStatus);

        // Persist both changes in the same transaction
        incidentRepository.save(incident);
        historyRepository.save(history);

        // Notify the original reporter
        notificationService.createStatusNotification(incident);
    }

    @Transactional(readOnly = true)
    public List<IncidentStatusHistory> getIncidentHistory(
            Long incidentId) {

        if (incidentId == null) {
            throw new IllegalArgumentException(
                    "Invalid incident ID.");
        }

        return historyRepository
                .findByIncidentIdOrderByChangedAtDesc(incidentId);
    }

    private String clean(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}
