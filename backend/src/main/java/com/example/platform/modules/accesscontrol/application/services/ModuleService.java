package com.example.platform.modules.accesscontrol.application.services;

import com.example.platform.modules.accesscontrol.application.events.ModuleCreatedEvent;
import com.example.platform.modules.accesscontrol.domain.entities.PlatformModule;
import com.example.platform.modules.accesscontrol.domain.repositories.PlatformModuleRepository;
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
public class ModuleService {

    private final PlatformModuleRepository repository;
    private final EventPublisher eventPublisher;

    public PlatformModule create(PlatformModule module) {
        PlatformModule saved = repository.save(module);
        eventPublisher.publish(new ModuleCreatedEvent(saved.getId(), saved.getCode(), saved.getName()));
        return saved;
    }

    public PlatformModule update(UUID id, PlatformModule updated) {
        PlatformModule existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("PlatformModule not found with id: " + id));
        existing.setCode(updated.getCode());
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        return repository.save(existing);
    }

    @Transactional(readOnly = true)
    public List<PlatformModule> list() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public PlatformModule getById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("PlatformModule not found with id: " + id));
    }

    public void enable(UUID id) {
        PlatformModule existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("PlatformModule not found with id: " + id));
        existing.setEnabled(true);
        repository.save(existing);
    }

    public void disable(UUID id) {
        PlatformModule existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("PlatformModule not found with id: " + id));
        existing.setEnabled(false);
        repository.save(existing);
    }

    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("PlatformModule not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
