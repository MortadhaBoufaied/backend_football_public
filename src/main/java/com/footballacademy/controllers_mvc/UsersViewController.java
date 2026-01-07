
package com.footballacademy.controllers_mvc;

import com.footballacademy.security.UserPrincipal;
import com.footballacademy.services.admin.AdminService;
import com.footballacademy.util.MediaUrlUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/view")
public class UsersViewController {

    private final AdminService adminService;

    public UsersViewController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users/new")
    public String create(@AuthenticationPrincipal UserPrincipal principal,
                         HttpServletRequest request,
                         Model model) {
        if (principal == null) return "redirect:/admin/view/auth/login";
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        model.addAttribute("activeMenu", "users");
        model.addAttribute("pageTitle", "Add User");
        model.addAttribute("user", principal.getUser());
        model.addAttribute("editId", null);
        model.addAttribute("userForm", null);
        return "admin/users/form";
    }

    @GetMapping("/users/{id}/edit")
    public String edit(@PathVariable Long id,
                       @AuthenticationPrincipal UserPrincipal principal,
                       HttpServletRequest request,
                       Model model) {
        if (principal == null) return "redirect:/admin/view/auth/login";
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        model.addAttribute("activeMenu", "users");
        model.addAttribute("pageTitle", "Edit User");
        model.addAttribute("user", principal.getUser());
        model.addAttribute("editId", id);
        model.addAttribute("userForm", adminService.getUserWithRoleEntity(id).getUser());
        return "admin/users/form";
    }
}
