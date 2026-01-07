
package com.footballacademy.controllers_mvc;

import com.footballacademy.security.UserPrincipal;
import com.footballacademy.services.parent.ParentService;
import com.footballacademy.util.MediaUrlUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/view")
public class ParentsViewController {

    private final ParentService parentService;

    public ParentsViewController(ParentService parentService) {
        this.parentService = parentService;
    }

    @GetMapping("/parents/new")
    public String create(@AuthenticationPrincipal UserPrincipal principal,
                         HttpServletRequest request,
                         Model model) {
        if (principal == null) return "redirect:/admin/view/auth/login";
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        model.addAttribute("activeMenu", "parents");
        model.addAttribute("pageTitle", "Add Parent");
        model.addAttribute("user", principal.getUser());
        model.addAttribute("editId", null);
        model.addAttribute("parentForm", null);
        return "admin/parents/form";
    }

    @GetMapping("/parents/{id}/edit")
    public String edit(@PathVariable Long id,
                       @AuthenticationPrincipal UserPrincipal principal,
                       HttpServletRequest request,
                       Model model) {
        if (principal == null) return "redirect:/admin/view/auth/login";
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        model.addAttribute("activeMenu", "parents");
        model.addAttribute("pageTitle", "Edit Parent");
        model.addAttribute("user", principal.getUser());
        model.addAttribute("editId", id);
        model.addAttribute("parentForm", parentService.getParentById(id));
        return "admin/parents/form";
    }
}
