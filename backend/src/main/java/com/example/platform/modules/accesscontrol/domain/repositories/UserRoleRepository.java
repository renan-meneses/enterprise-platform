package com.example.platform.modules.accesscontrol.domain.repositories;

import com.example.platform.modules.accesscontrol.domain.entities.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    List<UserRole> findByUserId(UUID userId);

    boolean existsByUserIdAndRoleCode(UUID userId, String roleCode);

    void deleteByUserIdAndRoleCode(UUID userId, String roleCode);
}
