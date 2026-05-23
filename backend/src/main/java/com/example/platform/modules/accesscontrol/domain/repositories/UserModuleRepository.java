package com.example.platform.modules.accesscontrol.domain.repositories;

import com.example.platform.modules.accesscontrol.domain.entities.UserModule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserModuleRepository extends JpaRepository<UserModule, Long> {

    List<UserModule> findByUserId(UUID userId);

    boolean existsByUserIdAndModuleCode(UUID userId, String moduleCode);

    void deleteByUserIdAndModuleCode(UUID userId, String moduleCode);
}
