package com.example.platform.shared.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider jwtTokenProvider;

    public OAuth2SuccessHandler(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        if (email == null) {
            email = oAuth2User.getAttribute("login") + "@oauth2.user";
        }

        UUID userId = UUID.randomUUID();

        String accessToken = jwtTokenProvider.generateAccessToken(
                userId, email, Set.of("USER"), Set.of(), Set.of());

        String refreshToken = jwtTokenProvider.generateRefreshToken(userId);

        String redirectUrl = "http://localhost:3000/oauth2/redirect"
                + "?token=" + accessToken
                + "&refreshToken=" + refreshToken
                + "&email=" + email
                + "&name=" + (name != null ? name : "");

        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}
