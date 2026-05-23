package com.example.platform.modules.accesscontrol.application.events;

import com.example.platform.shared.messaging.DomainEvent;

import java.util.UUID;

public class AccessRuleCreatedEvent extends DomainEvent {

    private final UUID ruleId;
    private final String moduleCode;

    public AccessRuleCreatedEvent(UUID ruleId, String moduleCode) {
        this.ruleId = ruleId;
        this.moduleCode = moduleCode;
    }

    public UUID getRuleId() {
        return ruleId;
    }

    public String getModuleCode() {
        return moduleCode;
    }
}
