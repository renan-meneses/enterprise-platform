package com.example.platform.modules.accesscontrol.domain.repositories;

import com.example.platform.modules.accesscontrol.domain.entities.UserPermission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserPermissionRepository extends JpaRepository<UserPermission, Long> {

    List<UserPermission> findByUserId(UUID userId);

    boolean existsByUserIdAndPermissionCode(UUID userId, String permissionCode);

    void deleteByUserIdAndPermissionCode(UUID userId, String permissionCode);
}
