package com.fiap.roombooking.interfaces.rest.dto;

import com.fiap.roombooking.application.command.CreateBookingCommand;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateBookingRequest(
        @NotNull(message = "é obrigatório") UUID roomId,
        @NotNull(message = "é obrigatório") UUID userId,
        @NotNull(message = "é obrigatório") LocalDateTime start,
        @NotNull(message = "é obrigatório") LocalDateTime end) {

    public CreateBookingCommand toCommand() {
        return new CreateBookingCommand(roomId, userId, start, end);
    }
}
