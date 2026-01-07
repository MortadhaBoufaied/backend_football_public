package com.footballacademy.controllers_mvc;

import com.footballacademy.services.auth.AuthService;
import com.footballacademy.util.MediaUrlUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Controller
@RequestMapping("/admin/view/auth")
public class AdminLoginController {

    private final AuthService authService;

    public AdminLoginController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage(HttpServletRequest request, Model model) {
        model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
        model.addAttribute("pageTitle", "Admin Login");
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpServletRequest request,
                        HttpServletResponse response,
                        Model model) {
        try {
            Map<String, Object> authResult = authService.authenticate(email, password);
            String access = (String) authResult.get("accessToken");
            String refresh = (String) authResult.get("refreshToken");

            Cookie accessCookie = new Cookie("accessToken", access);
            accessCookie.setHttpOnly(true);
            accessCookie.setPath("/");
            accessCookie.setMaxAge(24 * 60 * 60);
            response.addCookie(accessCookie);

            Cookie refreshCookie = new Cookie("refreshToken", refresh);
            refreshCookie.setHttpOnly(true);
            refreshCookie.setPath("/");
            refreshCookie.setMaxAge(7 * 24 * 60 * 60);
            response.addCookie(refreshCookie);

            // SameSite=Lax (best default)
            String sameSite = "Lax";
            response.addHeader("Set-Cookie",
                    "accessToken=" + URLEncoder.encode(access, StandardCharsets.UTF_8)
                            + "; Path=/; HttpOnly; Max-Age=" + (24 * 60 * 60)
                            + "; SameSite=" + sameSite);
            response.addHeader("Set-Cookie",
                    "refreshToken=" + URLEncoder.encode(refresh, StandardCharsets.UTF_8)
                            + "; Path=/; HttpOnly; Max-Age=" + (7 * 24 * 60 * 60)
                            + "; SameSite=" + sameSite);

            return "redirect:/admin/view/dashboard";

        } catch (Exception e) {
            model.addAttribute("baseUrl", MediaUrlUtil.baseUrl(request));
            model.addAttribute("error", "Invalid email or password");
            return "auth/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        Cookie a = new Cookie("accessToken", "");
        a.setPath("/");
        a.setMaxAge(0);
        response.addCookie(a);

        Cookie r = new Cookie("refreshToken", "");
        r.setPath("/");
        r.setMaxAge(0);
        response.addCookie(r);

        return "redirect:/admin/view/auth/login";
    }
}






