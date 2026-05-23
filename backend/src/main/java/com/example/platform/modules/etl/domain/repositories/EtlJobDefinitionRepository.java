package com.example.platform.modules.etl.domain.repositories;

import com.example.platform.modules.etl.domain.entities.EtlJobDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EtlJobDefinitionRepository extends JpaRepository<EtlJobDefinition, UUID> {
    Optional<EtlJobDefinition> findByName(String name);
    List<EtlJobDefinition> findByEnabledTrue();
}
