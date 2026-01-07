package com.footballacademy.controllers_mvc;

import com.footballacademy.security.UserPrincipal;
import com.footballacademy.util.MediaUrlUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/view")
public class AdminPagesController {

    private String page(UserPrincipal principal, HttpServletRequest request, Model model,
                        String active, String title, String template) {
        if (principal == null) return "redirect:/admin/view/auth/login";
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        model.addAttribute("activeMenu", active);
        model.addAttribute("pageTitle", title);
        model.addAttribute("user", principal.getUser());
        return template;
    }

    @GetMapping("/users")
    public String users(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        return page(p, r, m, "users", "Users", "admin/users/list");
    }

    @GetMapping("/trainers")
    public String trainers(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        return page(p, r, m, "trainers", "Trainers", "admin/trainers/list");
    }

    @GetMapping("/parents")
    public String parents(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        return page(p, r, m, "parents", "Parents", "admin/parents/list");
    }

    @GetMapping("/divisions")
    public String divisions(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        return page(p, r, m, "divisions", "Divisions", "admin/divisions/list");
    }

    @GetMapping("/activities")
    public String activities(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        return page(p, r, m, "activities", "Activities", "admin/activities/list");
    }

    @GetMapping("/calendar")
    public String calendar(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        return page(p, r, m, "calendar", "Calendar", "admin/activities/calendar");
    }

    @GetMapping("/payments")
    public String payments(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        return page(p, r, m, "payments", "Payments", "admin/payments/list");
    }

    @GetMapping("/payments/overview")
    public String paymentsOverview(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        return page(p, r, m, "payments", "Payments Overview", "admin/payments/overview");
    }

    @GetMapping("/notifications")
    public String notifications(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        return page(p, r, m, "notifications", "Notifications", "admin/notifications/list");
    }

    @GetMapping("/academy-info")
    public String academy(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        return page(p, r, m, "settings", "Academy Information", "admin/settings/academy-info");
    }

    @GetMapping("/chatbot-data")
    public String chatbot(@AuthenticationPrincipal UserPrincipal p, HttpServletRequest r, Model m) {
        return page(p, r, m, "settings", "Chatbot Data", "admin/settings/chatbot-data");
    }
}






