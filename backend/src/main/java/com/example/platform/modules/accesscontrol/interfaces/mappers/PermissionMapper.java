package com.example.platform.modules.accesscontrol.interfaces.mappers;

import com.example.platform.modules.accesscontrol.domain.entities.Permission;
import com.example.platform.modules.accesscontrol.interfaces.dtos.CreatePermissionRequest;
import com.example.platform.modules.accesscontrol.interfaces.dtos.PermissionResponse;
import com.example.platform.modules.accesscontrol.interfaces.dtos.UpdatePermissionRequest;
import org.springframework.stereotype.Component;

@Component
public class PermissionMapper {

    public Permission toEntity(CreatePermissionRequest request) {
        return Permission.builder()
                .code(request.code())
                .name(request.name())
                .description(request.description())
                .moduleCode(request.moduleCode())
                .build();
    }

    public Permission toEntity(UpdatePermissionRequest request) {
        return Permission.builder()
                .code(request.code())
                .name(request.name())
                .description(request.description())
                .moduleCode(request.moduleCode())
                .build();
    }

    public PermissionResponse toResponse(Permission permission) {
        return new PermissionResponse(
                permission.getId(),
                permission.getCode(),
                permission.getName(),
                permission.getDescription(),
                permission.getModuleCode(),
                permission.isEnabled(),
                permission.getCreatedAt(),
                permission.getUpdatedAt()
        );
    }
}
