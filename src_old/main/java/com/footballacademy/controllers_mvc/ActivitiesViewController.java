package com.footballacademy.controllers_mvc;

import com.footballacademy.security.UserPrincipal;
import com.footballacademy.util.MediaUrlUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/view")
public class ActivitiesViewController {

    // Removed: @GetMapping("/activities") list() — AdminPagesController serves the list page.

    @GetMapping("/activities/new")
    public String create(@AuthenticationPrincipal UserPrincipal principal,
                         HttpServletRequest request,
                         Model model) {
        if (principal == null) return "redirect:/admin/view/auth/login";
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        model.addAttribute("activeMenu", "activities");
        model.addAttribute("pageTitle", "Add Activity");
        model.addAttribute("user", principal.getUser());
        model.addAttribute("editId", null);
        return "admin/activities/form";
    }

    @GetMapping("/activities/{id}/edit")
    public String edit(@PathVariable Long id,
                       @AuthenticationPrincipal UserPrincipal principal,
                       HttpServletRequest request,
                       Model model) {
        if (principal == null) return "redirect:/admin/view/auth/login";
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        model.addAttribute("activeMenu", "activities");
        model.addAttribute("pageTitle", "Edit Activity");
        model.addAttribute("user", principal.getUser());
        model.addAttribute("editId", id);
        return "admin/activities/form";
    }
}




