package com.fiap.roombooking.interfaces.rest.dto;

import com.fiap.roombooking.domain.model.Role;
import com.fiap.roombooking.domain.model.User;

import java.util.UUID;

public record UserResponse(UUID id, String name, String email, Role role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
