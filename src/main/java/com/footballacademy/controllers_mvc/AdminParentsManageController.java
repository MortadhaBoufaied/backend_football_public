
package com.footballacademy.controllers_mvc;

import com.footballacademy.model.User;
import com.footballacademy.repository.ParentRepository;
import com.footballacademy.repository.UserRepository;
import com.footballacademy.services.auth.AuthService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminParentsManageController {

    private final AuthService authService;
    private final ParentRepository parentRepository;
    private final UserRepository userRepository;

    public AdminParentsManageController(AuthService authService,
                                       ParentRepository parentRepository,
                                       UserRepository userRepository) {
        this.authService = authService;
        this.parentRepository = parentRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/parents")
    public String create(@RequestParam String nom,
                         @RequestParam String email,
                         @RequestParam(required = false) String mdp) {
        User u = new User();
        u.setNom(nom);
        u.setEmail(email);
        u.setMdp(mdp == null || mdp.isBlank() ? "parent123" : mdp);
        u.setMainRole(User.UserRole.PARENT);
        authService.register(u);
        return "redirect:/admin/view/parents";
    }

    @PostMapping("/parents/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam String nom,
                         @RequestParam String email) {
        User u = userRepository.findById(id).orElseThrow();
        u.setNom(nom);
        u.setEmail(email);
        userRepository.save(u);
        return "redirect:/admin/view/parents";
    }

    @PostMapping("/parents/{id}/delete")
    public String delete(@PathVariable Long id) {
        parentRepository.deleteById(id);
        userRepository.deleteById(id);
        return "redirect:/admin/view/parents";
    }
}
