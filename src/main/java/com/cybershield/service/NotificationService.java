
package com.cybershield.service;

import com.cybershield.domain.Incident;
import com.cybershield.domain.Notification;
import com.cybershield.domain.User;
import com.cybershield.repository.NotificationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(
            NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public void createStatusNotification(Incident incident) {

        if (incident == null) {
            throw new IllegalArgumentException(
                    "Incident cannot be null."
            );
        }

        User reporter = incident.getReporter();

        if (reporter == null) {
            throw new IllegalArgumentException(
                    "Incident reporter not found."
            );
        }

        Notification notification = new Notification();

        notification.setUser(reporter);
        notification.setMessage(
                "The status of your incident (" +
                        incident.getReferenceCode() +
                        ") has been updated to " +
                        incident.getStatus() + "."
        );

        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<Notification> getUserNotifications(String email) {

        String normalizedEmail = normalizeEmail(email);

        return notificationRepository
                .findByUserEmailOrderByCreatedAtDesc(normalizedEmail);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(String email) {

        String normalizedEmail = normalizeEmail(email);

        return notificationRepository
                .countByUserEmailAndIsReadFalse(normalizedEmail);
    }

    @Transactional
    public void markAsRead(Long notificationId, String email) {

        if (notificationId == null) {
            throw new IllegalArgumentException(
                    "Notification ID is required."
            );
        }

        String normalizedEmail = normalizeEmail(email);

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Notification not found."
                        )
                );

        String ownerEmail = normalizeEmail(
                notification.getUser().getEmail()
        );

        if (!ownerEmail.equals(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "You cannot access this notification."
            );
        }

        if (!notification.isRead()) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }
    }

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "A valid email address is required."
            );
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }
}
