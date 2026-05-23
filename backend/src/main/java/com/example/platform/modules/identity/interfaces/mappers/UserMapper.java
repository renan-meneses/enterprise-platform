package com.example.platform.modules.identity.interfaces.mappers;

import com.example.platform.modules.identity.domain.entities.User;
import com.example.platform.modules.identity.interfaces.dtos.UserResponse;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.isEnabled(),
                user.getRoles(),
                user.getModules(),
                user.getPermissions(),
                user.getCreatedAt()
        );
    }
}
