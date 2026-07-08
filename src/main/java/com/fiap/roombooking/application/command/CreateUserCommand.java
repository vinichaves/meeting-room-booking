package com.fiap.roombooking.application.command;

import com.fiap.roombooking.domain.model.Role;

public record CreateUserCommand(String name, String email, Role role) {
}
