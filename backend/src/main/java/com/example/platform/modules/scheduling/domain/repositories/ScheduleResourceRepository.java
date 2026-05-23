package com.example.platform.modules.scheduling.domain.repositories;

import com.example.platform.modules.scheduling.domain.entities.ScheduleResource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ScheduleResourceRepository extends JpaRepository<ScheduleResource, UUID> {
    List<ScheduleResource> findByEnabledTrue();
}
