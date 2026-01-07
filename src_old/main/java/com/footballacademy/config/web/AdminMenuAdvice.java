package com.footballacademy.config.web;

import com.footballacademy.security.UserPrincipal;
import com.footballacademy.services.admin.AdminMenuService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(annotations = Controller.class)
public class AdminMenuAdvice {

    private final AdminMenuService menuService;

    public AdminMenuAdvice(AdminMenuService menuService) {
        this.menuService = menuService;
    }

    @ModelAttribute
    public void injectMenu(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        if (principal != null) {
            model.addAttribute("adminMenu", menuService.menuFor(principal.getUser()));
        }
    }
}


