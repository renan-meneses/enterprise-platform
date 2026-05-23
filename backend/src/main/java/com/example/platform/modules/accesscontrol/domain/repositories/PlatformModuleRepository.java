package com.example.platform.modules.accesscontrol.domain.repositories;

import com.example.platform.modules.accesscontrol.domain.entities.PlatformModule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlatformModuleRepository extends JpaRepository<PlatformModule, UUID> {

    Optional<PlatformModule> findByCode(String code);

    List<PlatformModule> findByEnabledTrue();

    boolean existsByCode(String code);
}
