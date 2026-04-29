package com.talentbridge.controller;

import com.talentbridge.entity.User;
import com.talentbridge.service.NotificationService;
import com.talentbridge.service.UserService;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.security.Principal;

@ControllerAdvice
public class NotificationControllerAdvice {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationControllerAdvice(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @ModelAttribute
    public void addNotificationCount(Principal principal, Model model) {
        if (principal != null) {
            User user = userService.findByEmail(principal.getName());
            if (user != null) {
                model.addAttribute("globalUnreadCount", notificationService.getUnreadCount(user));
                model.addAttribute("recentNotifications", notificationService.getRecentNotifications(user).stream().limit(5).toList());
            }
        }
    }
}
