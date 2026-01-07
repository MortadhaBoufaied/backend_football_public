package com.footballacademy.config.jwt;

import com.footballacademy.security.SecurityUtils;
import com.footballacademy.services.auth.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger LOG = Logger.getLogger(JwtAuthenticationFilter.class.getName());

    private final JwtService jwtService;
    private final org.springframework.security.core.userdetails.UserDetailsService userDetailsService;
    private final List<String> publicPaths;

    public JwtAuthenticationFilter(JwtService jwtService,
                                   org.springframework.security.core.userdetails.UserDetailsService userDetailsService,
                                   List<String> publicPaths) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.publicPaths = publicPaths;
    }

    private boolean isPublic(String pathWithoutContext) {
        return publicPaths.stream().anyMatch(pattern -> pathWithoutContext.matches(pattern));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws IOException, jakarta.servlet.ServletException {

        String uri = request.getRequestURI(); // includes context path
        String context = request.getContextPath() == null ? "" : request.getContextPath();
        String path = uri.startsWith(context) ? uri.substring(context.length()) : uri;

        LOG.log(Level.FINE, "Incoming request URI: {0}, context: {1}, path: {2}", new Object[]{uri, context, path});

        // If it's a public path -> continue
        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        // protect API and admin/view routes (use path without context)
        if (path.startsWith("/api/") || path.startsWith("/admin/view/")) {

            String token = extractToken(request);

            LOG.log(Level.FINE, "Extracted token: {0}", token != null ? "[present]" : "[null]");

            if (token != null && jwtService.isTokenValid(token)) {
                String username = jwtService.extractUsername(token);
                LOG.log(Level.FINE, "Token valid for username: {0}", username);

                UserDetails user = userDetailsService.loadUserByUsername(username);
                var auth = SecurityUtils.buildAuthentication(user, request);
                SecurityContextHolder.getContext().setAuthentication(auth);

            } else {
                // If it's an MVC view, let the request continue and let Spring handle redirection to login
                if (path.startsWith("/admin/view/")) {
                    LOG.log(Level.FINE, "No valid token for MVC path, allowing Spring Security to handle redirect.");
                    chain.doFilter(request, response);
                    return;
                }

                // For API routes, respond 401
                LOG.log(Level.FINE, "Unauthorized API request (no valid token).");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Unauthorized.");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {

        // 1) Authorization header
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring(7);
        }

        // 2) Cookie: accessToken
        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if ("accessToken".equals(c.getName())) {
                    return c.getValue();
                }
            }
        }

        // 3) Query param fallback (debug only)
        String t = request.getParameter("accessToken");
        if (t != null && !t.isBlank()) return t;

        return null;
    }
}






