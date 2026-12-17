package com.hashimoto1a.loja_api.dto.user;

import com.hashimoto1a.loja_api.enums.Role;
import com.hashimoto1a.loja_api.model.User;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponse(UUID id, String name, String email, Role role, LocalDateTime createdAt) {

    public static UserResponse from(User user){
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getCreateAt());
    }

}
