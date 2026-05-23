package com.example.platform.modules.accesscontrol.domain.repositories;

import com.example.platform.modules.accesscontrol.domain.entities.AccessRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccessRuleRepository extends JpaRepository<AccessRule, UUID> {

    Optional<AccessRule> findByModuleCodeAndResourceAndAction(String moduleCode, String resource, String action);

    List<AccessRule> findByModuleCode(String moduleCode);

    List<AccessRule> findByEnabledTrue();
}
