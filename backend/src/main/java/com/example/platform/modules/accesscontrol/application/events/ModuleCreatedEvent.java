package com.example.platform.modules.accesscontrol.application.events;

import com.example.platform.shared.messaging.DomainEvent;

import java.util.UUID;

public class ModuleCreatedEvent extends DomainEvent {

    private final UUID moduleId;
    private final String code;
    private final String name;

    public ModuleCreatedEvent(UUID moduleId, String code, String name) {
        this.moduleId = moduleId;
        this.code = code;
        this.name = name;
    }

    public UUID getModuleId() {
        return moduleId;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
