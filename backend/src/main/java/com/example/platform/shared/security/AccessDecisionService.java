package com.example.platform.shared.security;

import com.example.platform.modules.accesscontrol.domain.entities.AccessRule;
import com.example.platform.modules.accesscontrol.domain.entities.Permission;
import com.example.platform.modules.accesscontrol.domain.entities.PlatformModule;
import com.example.platform.modules.accesscontrol.domain.repositories.AccessRuleRepository;
import com.example.platform.modules.accesscontrol.domain.repositories.PermissionRepository;
import com.example.platform.modules.accesscontrol.domain.repositories.PlatformModuleRepository;
import com.example.platform.modules.identity.domain.entities.User;
import com.example.platform.modules.identity.domain.repositories.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class AccessDecisionService {

    private final UserRepository userRepository;
    private final PlatformModuleRepository moduleRepository;
    private final PermissionRepository permissionRepository;
    private final AccessRuleRepository accessRuleRepository;

    public AccessDecisionService(UserRepository userRepository,
                                  PlatformModuleRepository moduleRepository,
                                  PermissionRepository permissionRepository,
                                  AccessRuleRepository accessRuleRepository) {
        this.userRepository = userRepository;
        this.moduleRepository = moduleRepository;
        this.permissionRepository = permissionRepository;
        this.accessRuleRepository = accessRuleRepository;
    }

    public boolean canAccessModule(UUID userId, String moduleCode) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) return false;
        User user = userOpt.get();
        if (user.getRoles().contains("ADMIN")) return true;
        if (!user.getModules().contains(moduleCode)) return false;
        return moduleRepository.findByCode(moduleCode)
                .map(PlatformModule::isEnabled)
                .orElse(false);
    }

    public boolean hasPermission(UUID userId, String permissionCode) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) return false;
        User user = userOpt.get();
        if (user.getRoles().contains("ADMIN")) return true;
        if (!user.getPermissions().contains(permissionCode)) return false;
        return permissionRepository.findByCode(permissionCode)
                .map(Permission::isEnabled)
                .orElse(false);
    }

    public boolean canExecute(UUID userId, String moduleCode, String resource, String action) {
        if (!canAccessModule(userId, moduleCode)) {
            return false;
        }
        Optional<AccessRule> ruleOpt = accessRuleRepository
                .findByModuleCodeAndResourceAndAction(moduleCode, resource, action);
        if (ruleOpt.isEmpty()) return true;
        AccessRule rule = ruleOpt.get();
        if (!rule.isEnabled()) return false;
        return hasPermission(userId, rule.getRequiredPermission());
    }

    public void assertCanExecute(UUID userId, String moduleCode, String resource, String action) {
        if (!canExecute(userId, moduleCode, resource, action)) {
            throw new AccessDeniedException("Access denied for user " + userId
                    + " on module=" + moduleCode + " resource=" + resource + " action=" + action);
        }
    }

    public boolean isAdmin(UUID userId) {
        return userRepository.findById(userId)
                .map(user -> user.getRoles().contains("ADMIN"))
                .orElse(false);
    }

    public Set<String> getUserEffectivePermissions(UUID userId) {
        return userRepository.findById(userId)
                .map(user -> {
                    if (user.getRoles().contains("ADMIN")) {
                        return permissionRepository.findAll().stream()
                                .filter(Permission::isEnabled)
                                .map(Permission::getCode)
                                .collect(java.util.stream.Collectors.toSet());
                    }
                    Set<String> perms = new HashSet<>(user.getPermissions());
                    perms.removeIf(code -> permissionRepository.findByCode(code)
                            .map(p -> !p.isEnabled()).orElse(true));
                    return perms;
                })
                .orElse(new HashSet<>());
    }
}
