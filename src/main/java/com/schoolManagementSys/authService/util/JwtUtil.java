package com.schoolManagementSys.authService.util;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Set;
import com.schoolManagementSys.authService.model.Role;
import com.schoolManagementSys.authService.model.UserAccount;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.Jwts;


import java.util.Date;
import java.util.stream.Collectors;

@Component
public class JwtUtil {
    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expirationMs}")
    private long jwtExpirationMs;

    private SecretKey key;

    @PostConstruct
    public void init() {
        key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(UserAccount user) {

        Set<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return Jwts.builder()
                .subject(String.valueOf(user.getPersonId()))
                .issuer("authService")
                .claim("roles", roles)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(key)
                .compact();
    }

    public Long extractPersonId(String token) {
        return Long.parseLong(parseClaims(token).getSubject());
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .requireIssuer("authService")
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

//    public String extractUsername(String token) {
//        return String.parse
////        return extractClaim(token, Claims::getSubject);
//    }
//
//    public boolean isTokenValid(String token, User user) {
//        final String username = extractUsername(token);
//        return username.equals(user.getEmail()) && !isTokenExpired(token);
//    }
}
