package com.footballacademy.controllers_rest.auth;

import com.footballacademy.model.User;
import com.footballacademy.services.auth.AuthService;
import com.footballacademy.services.auth.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@Validated
public class AuthController {

    private final AuthService authService;
    @Autowired
    final JwtService jwtService;

    public static record LoginRequest(String email, String password) {}
    public static record SignupRequest(String nom, String email, String mdp, String mainRole) {}

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest body, HttpServletRequest request) {
        try {
            if (body.email() == null || body.email().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            if (body.password() == null || body.password().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Password is required"));
            }

            var response = authService.authenticate(body.email(), body.password());
            Object u = response.get("user");
            if (u instanceof User user) {
            }

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Authentication failed: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Login error: " + e.getMessage()));
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest body, HttpServletRequest request) {
        try {
            if (body.nom() == null || body.nom().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Name is required"));
            }
            if (body.email() == null || body.email().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
            }
            if (body.mdp() == null || body.mdp().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Password is required"));
            }
            if (body.mainRole() == null || body.mainRole().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "User role is required"));
            }

            User user = new User();
            user.setNom(body.nom());
            user.setEmail(body.email());
            user.setMdp(body.mdp());

            try {
                user.setMainRole(User.UserRole.valueOf(body.mainRole().toUpperCase()));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error",
                        "Invalid user role: " + body.mainRole() + ". Valid roles: PLAYER, PARENT, TRAINER, ADMIN"
                ));
            }

            User created = authService.register(user);

            // For response: seed default avatar if missing + absolute URL

            return ResponseEntity.status(HttpStatus.CREATED).body(created);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Registration failed: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Signup error: " + e.getMessage()));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestParam("refreshToken") String refreshToken) {
        try {
            if (refreshToken == null || refreshToken.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Refresh token is required"));
            }
            var tokens = authService.refreshToken(refreshToken);
            return ResponseEntity.ok(tokens);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid refresh token: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Token refresh error: " + e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            if (token == null || token.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Authorization token is required"));
            }
            String jwt = token.startsWith("Bearer ") ? token.substring(7) : token;
            authService.logout(jwt);
            return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Logout failed: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Logout error: " + e.getMessage()));
        }
    }

    

/**
 * Refresh access token using httpOnly refreshToken cookie (admin web flow).
 * Returns new accessToken and sets a new accessToken cookie.
 */
@PostMapping("/refresh-cookie")
public ResponseEntity<?> refreshCookie(HttpServletRequest request, HttpServletResponse response) {
    try {
        String refreshToken = null;
        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if ("refreshToken".equals(c.getName())) {
                    refreshToken = c.getValue();
                    break;
                }
            }
        }
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Refresh token cookie is missing"));
        }

        var tokens = authService.refreshToken(refreshToken);
        String newAccess = tokens.get("accessToken");

        Cookie accessCookie = new Cookie("accessToken", newAccess);
        accessCookie.setHttpOnly(true);
        accessCookie.setPath("/");
        accessCookie.setMaxAge(24 * 60 * 60);
        response.addCookie(accessCookie);

        return ResponseEntity.ok(tokens);
    } catch (RuntimeException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Invalid refresh token: " + e.getMessage()));
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Refresh error: " + e.getMessage()));
    }
}
@GetMapping("/validate")
    public ResponseEntity<Map<String, Object>> validate(
            @RequestHeader(value = "Authorization", required = false) String auth
    ) {
        if (auth == null || auth.isBlank() || !auth.startsWith("Bearer ")) {
            return ResponseEntity.ok(Map.of("valid", false, "reason", "missing_or_invalid_authorization_header"));
        }
        String token = auth.substring(7);
        boolean valid = jwtService.isTokenValid(token);
        return ResponseEntity.ok(Map.of("valid", valid));
    }
}






