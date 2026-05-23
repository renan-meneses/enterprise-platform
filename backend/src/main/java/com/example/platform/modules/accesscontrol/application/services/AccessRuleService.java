package com.example.platform.modules.accesscontrol.application.services;

import com.example.platform.modules.accesscontrol.application.events.AccessRuleCreatedEvent;
import com.example.platform.modules.accesscontrol.domain.entities.AccessRule;
import com.example.platform.modules.accesscontrol.domain.repositories.AccessRuleRepository;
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
public class AccessRuleService {

    private final AccessRuleRepository repository;
    private final EventPublisher eventPublisher;

    public AccessRule create(AccessRule rule) {
        AccessRule saved = repository.save(rule);
        eventPublisher.publish(new AccessRuleCreatedEvent(saved.getId(), saved.getModuleCode()));
        return saved;
    }

    public AccessRule update(UUID id, AccessRule updated) {
        AccessRule existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("AccessRule not found with id: " + id));
        existing.setModuleCode(updated.getModuleCode());
        existing.setResource(updated.getResource());
        existing.setAction(updated.getAction());
        existing.setRequiredPermission(updated.getRequiredPermission());
        return repository.save(existing);
    }

    @Transactional(readOnly = true)
    public List<AccessRule> list() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public AccessRule getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("AccessRule not found with id: " + id));
    }

    public void enable(UUID id) {
        AccessRule existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("AccessRule not found with id: " + id));
        existing.setEnabled(true);
        repository.save(existing);
    }

    public void disable(UUID id) {
        AccessRule existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("AccessRule not found with id: " + id));
        existing.setEnabled(false);
        repository.save(existing);
    }

    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("AccessRule not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
