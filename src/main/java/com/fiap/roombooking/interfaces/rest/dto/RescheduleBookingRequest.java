package com.fiap.roombooking.interfaces.rest.dto;

import com.fiap.roombooking.application.command.RescheduleBookingCommand;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record RescheduleBookingRequest(
        @NotNull(message = "é obrigatório") LocalDateTime start,
        @NotNull(message = "é obrigatório") LocalDateTime end) {

    public RescheduleBookingCommand toCommand(UUID bookingId) {
        return new RescheduleBookingCommand(bookingId, start, end);
    }
}
