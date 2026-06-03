package com.example.platform.modules.identity.application;

import com.example.platform.modules.identity.application.commands.CreateUserCommand;
import com.example.platform.modules.identity.application.events.UserCreatedEvent;
import com.example.platform.modules.identity.application.services.UserService;
import com.example.platform.modules.identity.domain.entities.User;
import com.example.platform.modules.identity.domain.repositories.UserRepository;
import com.example.platform.shared.exceptions.ConflictException;
import com.example.platform.shared.messaging.EventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private EventPublisher eventPublisher;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, passwordEncoder, eventPublisher);
    }

    @Test
    @DisplayName("createUser creates user with hashed password")
    void createUser_createsUserWithHashedPassword() {
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        User savedUser = User.builder()
                .id(UUID.randomUUID())
                .name("Test User")
                .email("test@example.com")
                .passwordHash("hashedPassword")
                .build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        CreateUserCommand cmd = new CreateUserCommand("Test User", "test@example.com", "password123");
        User result = userService.createUser(cmd);

        assertThat(result).isNotNull();
        assertThat(result.getPasswordHash()).isEqualTo("hashedPassword");

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getName()).isEqualTo("Test User");
        assertThat(userCaptor.getValue().getEmail()).isEqualTo("test@example.com");

        verify(eventPublisher).publish(eq("user.created"), any(UserCreatedEvent.class));
    }

    @Test
    @DisplayName("createUser throws when email exists")
    void createUser_emailExists_throwsConflictException() {
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        CreateUserCommand cmd = new CreateUserCommand("User", "existing@example.com", "password");

        assertThatThrownBy(() -> userService.createUser(cmd))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Email already registered");
    }

    @Test
    @DisplayName("disableUser sets enabled to false")
    void disableUser_setsEnabledToFalse() {
        UUID id = UUID.randomUUID();
        User user = User.builder()
                .id(id)
                .name("Test User")
                .enabled(true)
                .build();
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userService.disableUser(id);

        assertThat(result.isEnabled()).isFalse();
    }

    @Test
    @DisplayName("enableUser sets enabled to true")
    void enableUser_setsEnabledToTrue() {
        UUID id = UUID.randomUUID();
        User user = User.builder()
                .id(id)
                .name("Test User")
                .enabled(false)
                .build();
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userService.enableUser(id);

        assertThat(result.isEnabled()).isTrue();
    }

    @Test
    @DisplayName("findByEmail returns user when found")
    void findByEmail_returnsUserWhenFound() {
        UUID id = UUID.randomUUID();
        User user = User.builder()
                .id(id)
                .name("Test User")
                .email("test@example.com")
                .build();
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        Optional<User> result = userService.findByEmail("test@example.com");

        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("findByEmail returns empty when not found")
    void findByEmail_returnsEmptyWhenNotFound() {
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        Optional<User> result = userService.findByEmail("nonexistent@example.com");

        assertThat(result).isEmpty();
    }
}
