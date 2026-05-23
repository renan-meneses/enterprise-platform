package com.example.platform.shared.security;

import com.example.platform.modules.accesscontrol.domain.entities.Permission;
import com.example.platform.modules.accesscontrol.domain.entities.PlatformModule;
import com.example.platform.modules.accesscontrol.domain.repositories.AccessRuleRepository;
import com.example.platform.modules.accesscontrol.domain.repositories.PermissionRepository;
import com.example.platform.modules.accesscontrol.domain.repositories.PlatformModuleRepository;
import com.example.platform.modules.identity.domain.entities.User;
import com.example.platform.modules.identity.domain.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccessDecisionServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PlatformModuleRepository moduleRepository;
    @Mock
    private PermissionRepository permissionRepository;
    @Mock
    private AccessRuleRepository accessRuleRepository;

    private AccessDecisionService accessDecisionService;

    private UUID userId;
    private static final String MODULE_CODE = "IDENTITY";
    private static final String PERMISSION_CODE = "USER_READ";

    @BeforeEach
    void setUp() {
        accessDecisionService = new AccessDecisionService(
                userRepository, moduleRepository, permissionRepository, accessRuleRepository);
        userId = UUID.randomUUID();
    }

    @Test
    @DisplayName("admin user can access any module")
    void canAccessModule_adminUser_returnsTrue() {
        User admin = User.builder()
                .id(userId)
                .roles(Set.of("ADMIN"))
                .modules(Set.of())
                .permissions(Set.of())
                .build();
        when(userRepository.findById(userId)).thenReturn(Optional.of(admin));

        boolean result = accessDecisionService.canAccessModule(userId, MODULE_CODE);
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("non-admin cannot access module without assignment")
    void canAccessModule_nonAdminWithoutModule_returnsFalse() {
        User user = User.builder()
                .id(userId)
                .roles(Set.of("USER"))
                .modules(Set.of())
                .permissions(Set.of())
                .build();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        boolean result = accessDecisionService.canAccessModule(userId, MODULE_CODE);
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("non-admin can access module with assignment and enabled module")
    void canAccessModule_nonAdminWithEnabledModule_returnsTrue() {
        User user = User.builder()
                .id(userId)
                .roles(Set.of("USER"))
                .modules(Set.of(MODULE_CODE))
                .permissions(Set.of())
                .build();
        PlatformModule module = PlatformModule.builder()
                .code(MODULE_CODE)
                .enabled(true)
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(moduleRepository.findByCode(MODULE_CODE)).thenReturn(Optional.of(module));

        boolean result = accessDecisionService.canAccessModule(userId, MODULE_CODE);
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("user has permission if assigned and permission enabled")
    void hasPermission_assignedAndEnabled_returnsTrue() {
        User user = User.builder()
                .id(userId)
                .roles(Set.of("USER"))
                .modules(Set.of())
                .permissions(Set.of(PERMISSION_CODE))
                .build();
        Permission permission = Permission.builder()
                .code(PERMISSION_CODE)
                .enabled(true)
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(permissionRepository.findByCode(PERMISSION_CODE)).thenReturn(Optional.of(permission));

        boolean result = accessDecisionService.hasPermission(userId, PERMISSION_CODE);
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("user lacks permission if not assigned")
    void hasPermission_notAssigned_returnsFalse() {
        User user = User.builder()
                .id(userId)
                .roles(Set.of("USER"))
                .modules(Set.of())
                .permissions(Set.of())
                .build();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        boolean result = accessDecisionService.hasPermission(userId, PERMISSION_CODE);
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("isAdmin returns true when user has ADMIN role")
    void isAdmin_userHasAdminRole_returnsTrue() {
        User admin = User.builder()
                .id(userId)
                .roles(Set.of("ADMIN"))
                .build();
        when(userRepository.findById(userId)).thenReturn(Optional.of(admin));

        boolean result = accessDecisionService.isAdmin(userId);
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("isAdmin returns false when user does not have ADMIN role")
    void isAdmin_userDoesNotHaveAdminRole_returnsFalse() {
        User user = User.builder()
                .id(userId)
                .roles(Set.of("USER"))
                .build();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        boolean result = accessDecisionService.isAdmin(userId);
        assertThat(result).isFalse();
    }
}
