
package com.cybershield.controller;

import com.cybershield.service.NotificationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final NotificationService notificationService;

    public DashboardController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {

        String email = authentication.getName();

        model.addAttribute("email", email);

        String role = authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority();

        model.addAttribute("role", role);

        if ("ROLE_REPORTER".equals(role)) {
            model.addAttribute(
                    "notifications",
                    notificationService.getUserNotifications(email)
            );

            model.addAttribute(
                    "unreadCount",
                    notificationService.getUnreadCount(email)
            );
        }

        return "dashboard";
    }
}
