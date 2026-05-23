package com.example.platform.modules.accesscontrol.interfaces.mappers;

import com.example.platform.modules.accesscontrol.domain.entities.PlatformModule;
import com.example.platform.modules.accesscontrol.interfaces.dtos.CreateModuleRequest;
import com.example.platform.modules.accesscontrol.interfaces.dtos.ModuleResponse;
import org.springframework.stereotype.Component;

@Component
public class ModuleMapper {

    public PlatformModule toEntity(CreateModuleRequest request) {
        return PlatformModule.builder()
                .code(request.code())
                .name(request.name())
                .description(request.description())
                .build();
    }

    public PlatformModule toEntity(com.example.platform.modules.accesscontrol.interfaces.dtos.UpdateModuleRequest request) {
        return PlatformModule.builder()
                .code(request.code())
                .name(request.name())
                .description(request.description())
                .build();
    }

    public ModuleResponse toResponse(PlatformModule module) {
        return new ModuleResponse(
                module.getId(),
                module.getCode(),
                module.getName(),
                module.getDescription(),
                module.isEnabled(),
                module.getCreatedAt(),
                module.getUpdatedAt()
        );
    }
}
