package com.example.platform.modules.accesscontrol.application.events;

import com.example.platform.shared.messaging.DomainEvent;

import java.util.UUID;

public class PermissionCreatedEvent extends DomainEvent {

    private final UUID permissionId;
    private final String code;

    public PermissionCreatedEvent(UUID permissionId, String code) {
        this.permissionId = permissionId;
        this.code = code;
    }

    public UUID getPermissionId() {
        return permissionId;
    }

    public String getCode() {
        return code;
    }
}
