package com.fiap.roombooking.interfaces.rest.dto;

import com.fiap.roombooking.application.command.UpdateUserCommand;
import com.fiap.roombooking.domain.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UpdateUserRequest(
        @NotBlank(message = "é obrigatório") String name,
        @NotBlank(message = "é obrigatório") @Email(message = "deve ser um email válido") String email,
        @NotNull(message = "é obrigatório") Role role) {

    public UpdateUserCommand toCommand(UUID id) {
        return new UpdateUserCommand(id, name, email, role);
    }
}
