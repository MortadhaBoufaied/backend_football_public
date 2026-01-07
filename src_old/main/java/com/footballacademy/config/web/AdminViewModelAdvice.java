package com.footballacademy.config.web;

import com.footballacademy.security.UserPrincipal;
import com.footballacademy.util.MediaUrlUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Injects common model attributes for admin MVC pages.
 */
@ControllerAdvice(annotations = Controller.class)
public class AdminViewModelAdvice {

    @ModelAttribute
    public void injectCommon(HttpServletRequest request,
                             @AuthenticationPrincipal UserPrincipal principal,
                             Model model) {
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        if (principal != null) {
            model.addAttribute("user", principal.getUser());
        }

        // Determine active menu from /admin/view/{section}/...
        String uri = request.getRequestURI();
        String active = null;
        if (uri != null && uri.startsWith("/admin/view/")) {
            String rest = uri.substring("/admin/view/".length());
            if (rest != null && !rest.isBlank()) {
                String[] parts = rest.split("/");
                if (parts.length > 0) active = parts[0];
            }
        }
        model.addAttribute("activeMenu", active);
    }
}


