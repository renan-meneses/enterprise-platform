package com.example.platform.modules.accesscontrol.interfaces.mappers;

import com.example.platform.modules.accesscontrol.domain.entities.AccessRule;
import com.example.platform.modules.accesscontrol.interfaces.dtos.AccessRuleResponse;
import com.example.platform.modules.accesscontrol.interfaces.dtos.CreateAccessRuleRequest;
import com.example.platform.modules.accesscontrol.interfaces.dtos.UpdateAccessRuleRequest;
import org.springframework.stereotype.Component;

@Component
public class AccessRuleMapper {

    public AccessRule toEntity(CreateAccessRuleRequest request) {
        return AccessRule.builder()
                .moduleCode(request.moduleCode())
                .resource(request.resource())
                .action(request.action())
                .requiredPermission(request.requiredPermission())
                .build();
    }

    public AccessRule toEntity(UpdateAccessRuleRequest request) {
        return AccessRule.builder()
                .moduleCode(request.moduleCode())
                .resource(request.resource())
                .action(request.action())
                .requiredPermission(request.requiredPermission())
                .build();
    }

    public AccessRuleResponse toResponse(AccessRule rule) {
        return new AccessRuleResponse(
                rule.getId(),
                rule.getModuleCode(),
                rule.getResource(),
                rule.getAction(),
                rule.getRequiredPermission(),
                rule.isEnabled(),
                rule.getCreatedAt(),
                rule.getUpdatedAt()
        );
    }
}
