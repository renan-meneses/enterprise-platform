package com.example.platform.modules.identity.interfaces.controllers;

import com.example.platform.modules.identity.application.commands.CreateUserCommand;
import com.example.platform.modules.identity.application.services.UserService;
import com.example.platform.modules.identity.domain.entities.RefreshToken;
import com.example.platform.modules.identity.domain.entities.User;
import com.example.platform.modules.identity.domain.repositories.RefreshTokenRepository;
import com.example.platform.modules.identity.interfaces.dtos.CreateUserRequest;
import com.example.platform.modules.identity.interfaces.dtos.LoginRequest;
import com.example.platform.modules.identity.interfaces.dtos.LoginResponse;
import com.example.platform.modules.identity.interfaces.dtos.UserResponse;
import com.example.platform.modules.identity.interfaces.mappers.UserMapper;
import com.example.platform.shared.exceptions.BadRequestException;
import com.example.platform.shared.security.JwtTokenProvider;
import com.example.platform.shared.security.SecurityConstants;
import com.example.platform.shared.security.SecurityUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserService userService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserMapper userMapper;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtTokenProvider jwtTokenProvider,
                          UserService userService,
                          RefreshTokenRepository refreshTokenRepository,
                          UserMapper userMapper) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userService = userService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.userMapper = userMapper;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody CreateUserRequest request) {
        CreateUserCommand cmd = new CreateUserCommand(request.name(), request.email(), request.password());
        User user = userService.createUser(cmd);
        return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.toResponse(user));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        UUID userId = securityUser.getId();

        userService.updateLastLogin(userId);

        String accessToken = jwtTokenProvider.generateAccessToken(
                userId,
                securityUser.getEmail(),
                securityUser.getRoles(),
                securityUser.getPermissions(),
                securityUser.getModules()
        );

        String refreshTokenValue = jwtTokenProvider.generateRefreshToken(userId);

        RefreshToken refreshToken = RefreshToken.builder()
                .token(refreshTokenValue)
                .userId(userId)
                .expiresAt(LocalDateTime.now().plusDays(30))
                .build();
        refreshTokenRepository.save(refreshToken);

        User user = userService.getUserById(userId);
        UserResponse userResponse = userMapper.toResponse(user);

        LoginResponse response = new LoginResponse(
                accessToken,
                refreshTokenValue,
                SecurityConstants.TOKEN_TYPE,
                3600L,
                userResponse
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<LoginResponse> refreshToken(@RequestBody Map<String, String> body) {
        String tokenValue = body.get("refreshToken");
        if (tokenValue == null) {
            throw new BadRequestException("Refresh token is required");
        }

        RefreshToken stored = refreshTokenRepository.findByToken(tokenValue)
                .orElseThrow(() -> new BadRequestException("Invalid refresh token"));

        if (stored.isRevoked() || stored.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Refresh token has been revoked or expired");
        }

        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        UUID userId = jwtTokenProvider.getUserIdFromToken(tokenValue);
        User user = userService.getUserById(userId);

        String newAccessToken = jwtTokenProvider.generateAccessToken(
                userId,
                user.getEmail(),
                user.getRoles(),
                user.getPermissions(),
                user.getModules()
        );

        String newRefreshTokenValue = jwtTokenProvider.generateRefreshToken(userId);

        RefreshToken newRefreshToken = RefreshToken.builder()
                .token(newRefreshTokenValue)
                .userId(userId)
                .expiresAt(LocalDateTime.now().plusDays(30))
                .build();
        refreshTokenRepository.save(newRefreshToken);

        LoginResponse response = new LoginResponse(
                newAccessToken,
                newRefreshTokenValue,
                SecurityConstants.TOKEN_TYPE,
                3600L,
                userMapper.toResponse(user)
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody Map<String, String> body) {
        String tokenValue = body.get("refreshToken");
        if (tokenValue != null) {
            refreshTokenRepository.findByToken(tokenValue).ifPresent(token -> {
                token.setRevoked(true);
                refreshTokenRepository.save(token);
            });
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        User user = userService.getUserById(securityUser.getId());
        return ResponseEntity.ok(userMapper.toResponse(user));
    }
}
