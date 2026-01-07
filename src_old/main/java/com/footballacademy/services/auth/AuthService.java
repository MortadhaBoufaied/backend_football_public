// src/main/java/com/footballacademy/services/auth/AuthService.java
package com.footballacademy.services.auth;

import com.footballacademy.model.User;
import com.footballacademy.model.Role;
import com.footballacademy.repository.UserRepository;
import com.footballacademy.repository.RoleRepository;
import com.footballacademy.security.UserPrincipal;
import com.footballacademy.services.roles.RoleService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository; // NEW: inject role repo
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RoleService roleService;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,               // NEW
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            RoleService roleService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;         // NEW
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.roleService = roleService;
    }

    public Map<String, Object> authenticate(String email, String rawPassword) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, rawPassword)
        );
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        UserPrincipal principal = new UserPrincipal(user, null);
        String jwtToken = jwtService.generateToken(principal);
        String refreshToken = jwtService.generateRefreshToken(principal);
        Map<String, Object> response = new HashMap<>();
        response.put("user", user);            // roles will be present (EAGER fetch) if user_roles is populated
        response.put("accessToken", jwtToken);
        response.put("refreshToken", refreshToken);
        return response;
    }

    public User register(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        if (user.getMainRole() == null) {
            throw new RuntimeException("User role is required");
        }

        // 1) Save user with encoded password
        user.setMdp(passwordEncoder.encode(user.getMdp()));
        User savedUser = userRepository.save(user);

        // 2) Ensure a Role entity exists for the chosen main role,
        //    then link it to the user so user_roles is populated.
        Role baseRole = roleRepository.findByName(savedUser.getMainRole().name())
                .orElseThrow(() -> new RuntimeException("Role not found: " + user.getMainRole().name()));
        savedUser.getRoles().add(baseRole);
        savedUser = userRepository.save(savedUser); // persists join table row

        // 3) Create role-specific entity (Player/Parent/Trainer/Admin)
        roleService.createRoleSpecificEntity(savedUser);

        return savedUser;
    }

    public Map<String, String> refreshToken(String refreshToken) {
        String userEmail = jwtService.extractUsername(refreshToken);
        if (userEmail != null) {
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            UserPrincipal principal = new UserPrincipal(user, null);
            if (jwtService.isTokenValid(refreshToken, principal)) {
                String newAccessToken = jwtService.generateToken(principal);
                Map<String, String> tokens = new HashMap<>();
                tokens.put("accessToken", newAccessToken);
                return tokens;
            }
        }
        throw new RuntimeException("Invalid refresh token");
    }

    public void logout(String token) {
        if (!jwtService.isTokenValid(token)) {
            throw new RuntimeException("Invalid token");
        }
        // stateless JWT: nothing else to do (unless you manage a blacklist)
    }

    public User getCurrentUser(String token) {
        String userEmail = jwtService.extractUsername(token);
        return userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}






