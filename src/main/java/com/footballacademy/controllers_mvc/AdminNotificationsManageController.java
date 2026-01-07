
package com.footballacademy.controllers_mvc;

import com.footballacademy.security.UserPrincipal;
import com.footballacademy.services.notification.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminNotificationsManageController {

    private final NotificationService notificationService;

    public AdminNotificationsManageController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/notifications")
    public String create(@RequestParam String title,
                         @RequestParam String content,
                         @RequestParam Long userId,
                         @AuthenticationPrincipal UserPrincipal principal) {
        notificationService.addNotification(title, content, userId);
        return "redirect:/admin/view/notifications";
    }

    @PostMapping("/notifications/{id}/read")
    public String markRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return "redirect:/admin/view/notifications";
    }
}
