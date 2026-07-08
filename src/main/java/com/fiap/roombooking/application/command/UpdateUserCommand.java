package com.fiap.roombooking.application.command;

import com.fiap.roombooking.domain.model.Role;

import java.util.UUID;

public record UpdateUserCommand(UUID id, String name, String email, Role role) {
}
