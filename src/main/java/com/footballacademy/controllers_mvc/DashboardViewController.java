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
public class DashboardViewController {

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserPrincipal principal,
                            HttpServletRequest request,
                            Model model) {
        if (principal == null) {
            return "redirect:/admin/view/auth/login";
        }
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        model.addAttribute("activeMenu", "dashboard");
        model.addAttribute("pageTitle", "Dashboard");
        model.addAttribute("user", principal.getUser());
        return "admin/dashboard";
    }

    @GetMapping
    public String root() {
        return "redirect:/admin/view/dashboard";
    }
}






