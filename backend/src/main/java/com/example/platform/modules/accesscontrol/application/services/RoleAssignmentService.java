package com.example.platform.modules.accesscontrol.application.services;

import com.example.platform.modules.accesscontrol.domain.repositories.PermissionRepository;
import com.example.platform.modules.accesscontrol.domain.repositories.PlatformModuleRepository;
import com.example.platform.modules.accesscontrol.domain.repositories.RoleRepository;
import com.example.platform.modules.identity.domain.entities.User;
import com.example.platform.modules.identity.domain.repositories.UserRepository;
import com.example.platform.shared.exceptions.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class RoleAssignmentService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final PlatformModuleRepository platformModuleRepository;
    private final UserRepository userRepository;

    public RoleAssignmentService(RoleRepository roleRepository,
                                  PermissionRepository permissionRepository,
                                  PlatformModuleRepository platformModuleRepository,
                                  UserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.platformModuleRepository = platformModuleRepository;
        this.userRepository = userRepository;
    }

    public void assignRoleToUser(UUID userId, String roleCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));
        roleRepository.findByCode(roleCode)
                .orElseThrow(() -> new EntityNotFoundException("Role not found with code: " + roleCode));
        user.getRoles().add(roleCode);
        userRepository.save(user);
    }

    public void removeRoleFromUser(UUID userId, String roleCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));
        user.getRoles().remove(roleCode);
        userRepository.save(user);
    }

    public void assignPermissionToUser(UUID userId, String permissionCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));
        permissionRepository.findByCode(permissionCode)
                .orElseThrow(() -> new EntityNotFoundException("Permission not found with code: " + permissionCode));
        user.getPermissions().add(permissionCode);
        userRepository.save(user);
    }

    public void removePermissionFromUser(UUID userId, String permissionCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));
        user.getPermissions().remove(permissionCode);
        userRepository.save(user);
    }

    public void assignModuleToUser(UUID userId, String moduleCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));
        platformModuleRepository.findByCode(moduleCode)
                .orElseThrow(() -> new EntityNotFoundException("PlatformModule not found with code: " + moduleCode));
        user.getModules().add(moduleCode);
        userRepository.save(user);
    }

    public void removeModuleFromUser(UUID userId, String moduleCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));
        user.getModules().remove(moduleCode);
        userRepository.save(user);
    }
}
