package com.fiap.roombooking.interfaces.rest.dto;

import com.fiap.roombooking.application.command.UpdateRoomCommand;
import com.fiap.roombooking.domain.model.Resource;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.Set;
import java.util.UUID;

public record UpdateRoomRequest(
        @NotBlank(message = "é obrigatório") String name,
        @NotBlank(message = "é obrigatória") String location,
        @Min(value = 1, message = "deve ser no mínimo 1") int capacity,
        Set<Resource> resources) {

    public UpdateRoomCommand toCommand(UUID id) {
        return new UpdateRoomCommand(id, name, location, capacity, resources);
    }
}
