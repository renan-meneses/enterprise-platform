package com.example.platform.modules.accesscontrol.application.services;

import com.example.platform.modules.accesscontrol.application.events.PermissionCreatedEvent;
import com.example.platform.modules.accesscontrol.domain.entities.Permission;
import com.example.platform.modules.accesscontrol.domain.repositories.PermissionRepository;
import com.example.platform.shared.exceptions.EntityNotFoundException;
import com.example.platform.shared.messaging.EventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository repository;
    private final EventPublisher eventPublisher;

    public Permission create(Permission permission) {
        Permission saved = repository.save(permission);
        eventPublisher.publish(new PermissionCreatedEvent(saved.getId(), saved.getCode()));
        return saved;
    }

    public Permission update(UUID id, Permission updated) {
        Permission existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Permission not found with id: " + id));
        existing.setCode(updated.getCode());
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setModuleCode(updated.getModuleCode());
        return repository.save(existing);
    }

    @Transactional(readOnly = true)
    public List<Permission> list() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Permission getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Permission not found with id: " + id));
    }

    public void enable(UUID id) {
        Permission existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Permission not found with id: " + id));
        existing.setEnabled(true);
        repository.save(existing);
    }

    public void disable(UUID id) {
        Permission existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Permission not found with id: " + id));
        existing.setEnabled(false);
        repository.save(existing);
    }

    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Permission not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
