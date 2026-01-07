
package com.footballacademy.config.jwt;

import com.footballacademy.security.SecurityUtils;
import com.footballacademy.services.auth.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT auth filter that supports:
 *  - Authorization: Bearer <token>
 *  - Cookie: accessToken
 *
 * Uses Ant-style patterns (e.g. /css/**) for public paths.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final List<String> publicAntPatterns;
    private final AntPathMatcher ant = new AntPathMatcher();

    public JwtAuthenticationFilter(JwtService jwtService,
                                   UserDetailsService userDetailsService,
                                   List<String> publicAntPatterns) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.publicAntPatterns = publicAntPatterns;
    }

    private boolean isPublic(String path) {
        if (path == null) return true;
        for (String pat : publicAntPatterns) {
            if (ant.match(pat, path)) return true;
        }
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws IOException, ServletException {

        String uri = request.getRequestURI();
        String context = request.getContextPath() == null ? "" : request.getContextPath();
        String path = (uri != null && uri.startsWith(context)) ? uri.substring(context.length()) : uri;

        // Public paths -> skip
        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Try to authenticate (for any non-public request)
        String token = extractToken(request);
        if (token != null && jwtService.isTokenValid(token)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String username = jwtService.extractUsername(token);
            UserDetails user = userDetailsService.loadUserByUsername(username);
            var auth = SecurityUtils.buildAuthentication(user, request);
            SecurityContextHolder.getContext().setAuthentication(auth);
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
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("accessToken".equals(c.getName())) {
                    return c.getValue();
                }
            }
        }
        // 3) Optional query param fallback (debug only)
        String t = request.getParameter("accessToken");
        if (t != null && !t.isBlank()) return t;
        return null;
    }
}
