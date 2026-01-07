package com.footballacademy.services.auth;

import com.footballacademy.security.UserPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.secret:404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970}")
    private String secretKey;

    @Value("${jwt.expiration:86400000}") // 24 hours default
    private long jwtExpiration;

    @Value("${jwt.refresh-expiration:604800000}") // 7 days default
    private long refreshExpiration;

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Long extractUserId(String token) {
        final Claims claims = extractAllClaims(token);
        return claims.get("userId", Long.class);
    }

    public String extractUserRole(String token) {
        final Claims claims = extractAllClaims(token);
        return claims.get("role", String.class);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        if (userDetails instanceof UserPrincipal userPrincipal) {
            extraClaims.put("userId", userPrincipal.getId());
            extraClaims.put("role", userPrincipal.getMainRole().name());
        }
        return buildToken(extraClaims, userDetails, jwtExpiration);
    }

    public String generateToken(Authentication authentication) {
        return generateToken(new HashMap<>(), authentication);
    }

    public String generateToken(Map<String, Object> extraClaims, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        extraClaims.put("userId", userPrincipal.getId());
        extraClaims.put("role", userPrincipal.getMainRole().name());
        return buildToken(extraClaims, userPrincipal, jwtExpiration);
    }

    public String generateRefreshToken(UserDetails userDetails) {
        return buildToken(new HashMap<>(), userDetails, refreshExpiration);
    }

    public String generateRefreshToken(Authentication authentication) {
        return buildToken(new HashMap<>(), authentication, refreshExpiration);
    }

    private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails, long expiration) {
        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private String buildToken(Map<String, Object> extraClaims, Authentication authentication, long expiration) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return buildToken(extraClaims, userPrincipal, expiration);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    public boolean isTokenValid(String token) {
        try {
            return !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isTokenValidForUser(String token, String username) {
        try {
            final String tokenUsername = extractUsername(token);
            return (username.equals(tokenUsername)) && !isTokenExpired(token);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isTokenAboutToExpire(String token, long thresholdMs) {
        try {
            Date expiration = extractExpiration(token);
            long timeUntilExpiration = expiration.getTime() - System.currentTimeMillis();
            return timeUntilExpiration <= thresholdMs;
        } catch (Exception e) {
            return true;
        }
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSignInKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            throw new RuntimeException("Invalid JWT token", e);
        }
    }

    private Key getSignInKey() {
        try {
            byte[] keyBytes = Decoders.BASE64.decode(secretKey);
            return Keys.hmacShaKeyFor(keyBytes);
        } catch (Exception e) {
            throw new RuntimeException("Invalid JWT secret key", e);
        }
    }

    public long getTimeUntilExpiration(String token) {
        try {
            Date expiration = extractExpiration(token);
            return expiration.getTime() - System.currentTimeMillis();
        } catch (Exception e) {
            return -1;
        }
    }

    public Map<String, Object> getTokenInfo(String token) {
        Map<String, Object> info = new HashMap<>();
        try {
            Claims claims = extractAllClaims(token);
            info.put("username", claims.getSubject());
            info.put("userId", claims.get("userId"));
            info.put("role", claims.get("role"));
            info.put("issuedAt", claims.getIssuedAt());
            info.put("expiration", claims.getExpiration());
            info.put("timeUntilExpiration", getTimeUntilExpiration(token));
            return info;
        } catch (Exception e) {
            info.put("error", "Invalid token");
            return info;
        }
    }

    // Token validation with detailed error information
    public TokenValidationResult validateToken(String token) {
        try {
            if (token == null || token.trim().isEmpty()) {
                return new TokenValidationResult(false, "Token is null or empty");
            }

            Claims claims = extractAllClaims(token);

            if (isTokenExpired(token)) {
                return new TokenValidationResult(false, "Token has expired");
            }

            if (claims.getSubject() == null || claims.getSubject().isEmpty()) {
                return new TokenValidationResult(false, "Token subject is invalid");
            }

            return new TokenValidationResult(true, "Token is valid", claims);

        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            return new TokenValidationResult(false, "Token has expired");
        } catch (io.jsonwebtoken.MalformedJwtException e) {
            return new TokenValidationResult(false, "Token is malformed");
        } catch (io.jsonwebtoken.SignatureException e) {
            return new TokenValidationResult(false, "Token signature is invalid");
        } catch (io.jsonwebtoken.UnsupportedJwtException e) {
            return new TokenValidationResult(false, "Token is unsupported");
        } catch (IllegalArgumentException e) {
            return new TokenValidationResult(false, "Token is null or empty");
        } catch (Exception e) {
            return new TokenValidationResult(false, "Invalid token: " + e.getMessage());
        }
    }

    // Token validation result class
    public static class TokenValidationResult {
        private final boolean valid;
        private final String message;
        private final Claims claims;

        public TokenValidationResult(boolean valid, String message) {
            this(valid, message, null);
        }

        public TokenValidationResult(boolean valid, String message, Claims claims) {
            this.valid = valid;
            this.message = message;
            this.claims = claims;
        }

        public boolean isValid() {
            return valid;
        }

        public String getMessage() {
            return message;
        }

        public Claims getClaims() {
            return claims;
        }

        public String getUsername() {
            return claims != null ? claims.getSubject() : null;
        }

        public Long getUserId() {
            return claims != null ? claims.get("userId", Long.class) : null;
        }

        public String getRole() {
            return claims != null ? claims.get("role", String.class) : null;
        }
    }

    // Optional: Getter methods for debugging and configuration
    public String getSecretKey() {
        return secretKey;
    }

    public long getJwtExpiration() {
        return jwtExpiration;
    }

    public long getRefreshExpiration() {
        return refreshExpiration;
    }

    public void setJwtExpiration(long jwtExpiration) {
        this.jwtExpiration = jwtExpiration;
    }

    public void setRefreshExpiration(long refreshExpiration) {
        this.refreshExpiration = refreshExpiration;
    }

    // Utility method to create a token with custom expiration
    public String createTokenWithCustomExpiration(UserDetails userDetails, long expirationMs) {
        Map<String, Object> claims = new HashMap<>();
        if (userDetails instanceof UserPrincipal userPrincipal) {
            claims.put("userId", userPrincipal.getId());
            claims.put("role", userPrincipal.getMainRole().name());
        }
        return buildToken(claims, userDetails, expirationMs);
    }

    // Method to refresh a token that's about to expire
    public String refreshTokenIfNeeded(String token, UserDetails userDetails, long thresholdMs) {
        if (isTokenAboutToExpire(token, thresholdMs)) {
            return generateToken(userDetails);
        }
        return token;
    }

    // Method to validate token and return detailed user information
    public UserInfo extractUserInfo(String token) {
        TokenValidationResult validation = validateToken(token);
        if (!validation.isValid()) {
            throw new RuntimeException("Invalid token: " + validation.getMessage());
        }

        Claims claims = validation.getClaims();
        return new UserInfo(
                claims.getSubject(),
                claims.get("userId", Long.class),
                claims.get("role", String.class),
                claims.getIssuedAt(),
                claims.getExpiration()
        );
    }

    // User info DTO
    public static class UserInfo {
        private final String username;
        private final Long userId;
        private final String role;
        private final Date issuedAt;
        private final Date expiration;

        public UserInfo(String username, Long userId, String role, Date issuedAt, Date expiration) {
            this.username = username;
            this.userId = userId;
            this.role = role;
            this.issuedAt = issuedAt;
            this.expiration = expiration;
        }

        public String getUsername() { return username; }
        public Long getUserId() { return userId; }
        public String getRole() { return role; }
        public Date getIssuedAt() { return issuedAt; }
        public Date getExpiration() { return expiration; }
        public boolean isExpired() { return expiration.before(new Date()); }
        public long getTimeUntilExpiration() { return expiration.getTime() - System.currentTimeMillis(); }
    }

    // Batch token validation
    public Map<String, TokenValidationResult> validateTokens(Map<String, String> tokens) {
        Map<String, TokenValidationResult> results = new HashMap<>();
        for (Map.Entry<String, String> entry : tokens.entrySet()) {
            results.put(entry.getKey(), validateToken(entry.getValue()));
        }
        return results;
    }

    // Token cleanup utility
    public void cleanExpiredTokensFromMap(Map<String, String> tokenMap) {
        tokenMap.entrySet().removeIf(entry -> !isTokenValid(entry.getValue()));
    }
}






