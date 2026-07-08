package com.fiap.roombooking.interfaces.rest.dto;

import com.fiap.roombooking.application.command.CreateRoomCommand;
import com.fiap.roombooking.domain.model.Resource;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.Set;

public record CreateRoomRequest(
        @NotBlank(message = "é obrigatório") String name,
        @NotBlank(message = "é obrigatória") String location,
        @Min(value = 1, message = "deve ser no mínimo 1") int capacity,
        Set<Resource> resources) {

    public CreateRoomCommand toCommand() {
        return new CreateRoomCommand(name, location, capacity, resources);
    }
}
