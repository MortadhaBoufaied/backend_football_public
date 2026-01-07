package com.footballacademy.controllers_mvc;

import com.footballacademy.security.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@Controller
@RequestMapping("/admin/view")
public class AdminModulesController {

    // Use Map.ofEntries to support more than 10 key-value pairs
    private static final Map<String, String> MODULES = Map.ofEntries(
            Map.entry("users", "admin/users/list"),
            Map.entry("trainers", "admin/trainers/list"),
            Map.entry("parents", "admin/parents/list"),
            Map.entry("players", "admin/players/list"),
            Map.entry("divisions", "admin/divisions/list"),
            Map.entry("activities", "admin/activities/list"),
            Map.entry("calendar", "admin/activities/calendar"),
            Map.entry("payments", "admin/payments/list"),
            Map.entry("notifications", "admin/notifications/list"),
            Map.entry("academy-info", "admin/settings/academy-info"),
            Map.entry("chatbot-data", "admin/settings/chatbot-data")
    );

    @GetMapping("/{section}")
    public String section(@PathVariable String section,
                          @AuthenticationPrincipal UserPrincipal principal,
                          Model model) {
        if (principal == null) return "redirect:/admin/view/auth/login";

        String tpl = MODULES.get(section);
        if (tpl == null) return "error/404";

        model.addAttribute("pageTitle", titleize(section));
        return tpl;
    }

    @GetMapping("/sections")
    @ResponseBody
    public Set<String> availableSections() {
        return MODULES.keySet();
    }

    private String titleize(String s) {
        if (s == null || s.isBlank()) return "";
        String t = s.replace('-', ' ');
        return Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }
}


