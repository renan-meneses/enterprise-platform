package com.example.platform.shared.security;

import com.example.platform.shared.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.Set;
import java.util.UUID;

@Component
public class JwtTokenProvider {

    private final JwtProperties jwtProperties;

    private SecretKey secretKey;
    private long accessExpiration;
    private long refreshExpiration;

    public JwtTokenProvider(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    @PostConstruct
    public void init() {
        byte[] keyBytes = Base64.getDecoder().decode(jwtProperties.secret());
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.accessExpiration = jwtProperties.accessExpirationSeconds();
        this.refreshExpiration = jwtProperties.refreshExpirationSeconds();
    }

    public String generateAccessToken(UUID userId, String email, Set<String> roles, Set<String> permissions, Set<String> modules) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessExpiration * 1000);

        return Jwts.builder()
                .claims()
                    .add(SecurityConstants.USER_ID_CLAIM, userId.toString())
                    .add(SecurityConstants.ROLES_CLAIM, roles)
                    .add(SecurityConstants.PERMISSIONS_CLAIM, permissions)
                    .add(SecurityConstants.MODULES_CLAIM, modules)
                    .subject(email)
                    .issuedAt(now)
                    .expiration(expiry)
                    .and()
                .signWith(secretKey)
                .compact();
    }

    public String generateRefreshToken(UUID userId) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + refreshExpiration * 1000);

        return Jwts.builder()
                .claims()
                    .add(SecurityConstants.USER_ID_CLAIM, userId.toString())
                    .subject(userId.toString())
                    .issuedAt(now)
                    .expiration(expiry)
                    .and()
                .signWith(secretKey)
                .compact();
    }

    public UUID getUserIdFromToken(String token) {
        return UUID.fromString(getClaims(token).get(SecurityConstants.USER_ID_CLAIM, String.class));
    }

    public String getEmailFromToken(String token) {
        return getClaims(token).getSubject();
    }

    public boolean validateToken(String token) {
        try {
            getClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
