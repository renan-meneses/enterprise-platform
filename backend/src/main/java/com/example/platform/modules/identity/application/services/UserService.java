package com.example.platform.modules.identity.application.services;

import com.example.platform.modules.identity.application.commands.ChangePasswordCommand;
import com.example.platform.modules.identity.application.commands.CreateUserCommand;
import com.example.platform.modules.identity.application.commands.UpdateUserCommand;
import com.example.platform.modules.identity.application.events.UserCreatedEvent;
import com.example.platform.modules.identity.domain.entities.User;
import com.example.platform.modules.identity.domain.repositories.UserRepository;
import com.example.platform.shared.exceptions.BadRequestException;
import com.example.platform.shared.exceptions.ConflictException;
import com.example.platform.shared.exceptions.EntityNotFoundException;
import com.example.platform.shared.messaging.EventPublisher;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EventPublisher eventPublisher;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, EventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.eventPublisher = eventPublisher;
    }

    public User createUser(CreateUserCommand cmd) {
        if (userRepository.existsByEmail(cmd.email())) {
            throw new ConflictException("Email already registered: " + cmd.email());
        }

        User user = User.builder()
                .name(cmd.name())
                .email(cmd.email())
                .passwordHash(passwordEncoder.encode(cmd.password()))
                .build();

        user = userRepository.save(user);

        eventPublisher.publish("user.created", new UserCreatedEvent(user.getId(), user.getName(), user.getEmail()));

        return user;
    }

    public User updateUser(UUID id, UpdateUserCommand cmd) {
        User user = getUserById(id);
        user.setName(cmd.name());
        user.setEmail(cmd.email());
        return userRepository.save(user);
    }

    public User disableUser(UUID id) {
        User user = getUserById(id);
        user.setEnabled(false);
        return userRepository.save(user);
    }

    public User enableUser(UUID id) {
        User user = getUserById(id);
        user.setEnabled(true);
        return userRepository.save(user);
    }

    public List<User> listUsers() {
        return userRepository.findAll();
    }

    public User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
    }

    public void changePassword(UUID id, ChangePasswordCommand cmd) {
        User user = getUserById(id);
        if (!passwordEncoder.matches(cmd.currentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(cmd.newPassword()));
        userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public void updateLastLogin(UUID id) {
        User user = getUserById(id);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
    }
}
