package com.example.platform.shared.security;

import com.example.platform.shared.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtTokenProviderTest {

    private static final String BASE64_SECRET = Base64.getEncoder().encodeToString(
            "thisIsASecretKeyThatIsAtLeast256BitsLongForHS256Algorithm0123456789".getBytes()
    );

    @Mock
    private JwtProperties jwtProperties;

    private JwtTokenProvider jwtTokenProvider;

    private UUID userId;
    private String email;

    @BeforeEach
    void setUp() {
        when(jwtProperties.secret()).thenReturn(BASE64_SECRET);
        when(jwtProperties.accessExpirationSeconds()).thenReturn(3600L);
        when(jwtProperties.refreshExpirationSeconds()).thenReturn(86400L);

        jwtTokenProvider = new JwtTokenProvider(jwtProperties);
        jwtTokenProvider.init();

        userId = UUID.randomUUID();
        email = "test@example.com";
    }

    @Test
    @DisplayName("generateAccessToken returns non-null token")
    void generateAccessToken_returnsNonNullToken() {
        String token = jwtTokenProvider.generateAccessToken(
                userId, email, Set.of("USER"), Set.of("USER_READ"), Set.of("IDENTITY"));
        assertThat(token).isNotNull();
    }

    @Test
    @DisplayName("validateToken returns true for valid token")
    void validateToken_returnsTrueForValidToken() {
        String token = jwtTokenProvider.generateAccessToken(
                userId, email, Set.of("USER"), Set.of("USER_READ"), Set.of("IDENTITY"));
        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
    }

    @Test
    @DisplayName("validateToken returns false for expired token")
    void validateToken_returnsFalseForExpiredToken() {
        SecretKey key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(BASE64_SECRET));
        String expiredToken = Jwts.builder()
                .claims()
                    .add(SecurityConstants.USER_ID_CLAIM, userId.toString())
                    .add(SecurityConstants.ROLES_CLAIM, Set.of("USER"))
                    .add(SecurityConstants.PERMISSIONS_CLAIM, Set.of("USER_READ"))
                    .add(SecurityConstants.MODULES_CLAIM, Set.of("IDENTITY"))
                    .subject(email)
                    .issuedAt(new java.util.Date(System.currentTimeMillis() - 100000))
                    .expiration(new java.util.Date(System.currentTimeMillis() - 50000))
                    .and()
                .signWith(key)
                .compact();

        assertThat(jwtTokenProvider.validateToken(expiredToken)).isFalse();
    }

    @Test
    @DisplayName("getUserIdFromToken returns correct UUID")
    void getUserIdFromToken_returnsCorrectUserId() {
        String token = jwtTokenProvider.generateAccessToken(
                userId, email, Set.of("USER"), Set.of("USER_READ"), Set.of("IDENTITY"));
        UUID extracted = jwtTokenProvider.getUserIdFromToken(token);
        assertThat(extracted).isEqualTo(userId);
    }

    @Test
    @DisplayName("getEmailFromToken returns correct email")
    void getEmailFromToken_returnsCorrectEmail() {
        String token = jwtTokenProvider.generateAccessToken(
                userId, email, Set.of("USER"), Set.of("USER_READ"), Set.of("IDENTITY"));
        String extracted = jwtTokenProvider.getEmailFromToken(token);
        assertThat(extracted).isEqualTo(email);
    }
}
