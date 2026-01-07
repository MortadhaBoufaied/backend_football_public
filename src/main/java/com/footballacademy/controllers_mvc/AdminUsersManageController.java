
package com.footballacademy.controllers_mvc;

import com.footballacademy.model.User;
import com.footballacademy.services.admin.AdminService;
import com.footballacademy.services.auth.AuthService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminUsersManageController {

    private final AuthService authService;
    private final AdminService adminService;

    public AdminUsersManageController(AuthService authService, AdminService adminService) {
        this.authService = authService;
        this.adminService = adminService;
    }

    @PostMapping("/users")
    public String create(@RequestParam String nom,
                         @RequestParam String email,
                         @RequestParam(required = false) String mdp,
                         @RequestParam(defaultValue = "PLAYER") String mainRole) {
        User u = new User();
        u.setNom(nom);
        u.setEmail(email);
        u.setMdp(mdp == null || mdp.isBlank() ? "user123" : mdp);
        u.setMainRole(User.UserRole.valueOf(mainRole.toUpperCase()));
        authService.register(u);
        return "redirect:/admin/view/users";
    }

    @PostMapping("/users/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam String nom,
                         @RequestParam String email,
                         @RequestParam(defaultValue = "PLAYER") String mainRole) {
        User patch = new User();
        patch.setNom(nom);
        patch.setEmail(email);
        patch.setMainRole(User.UserRole.valueOf(mainRole.toUpperCase()));
        adminService.updateUser(id, patch);
        return "redirect:/admin/view/users";
    }

    @PostMapping("/users/{id}/delete")
    public String delete(@PathVariable Long id) {
        adminService.deleteUser(id);
        return "redirect:/admin/view/users";
    }
}
