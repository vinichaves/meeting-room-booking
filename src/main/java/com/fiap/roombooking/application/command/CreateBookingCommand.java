package com.fiap.roombooking.application.command;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateBookingCommand(UUID roomId, UUID userId, LocalDateTime start, LocalDateTime end) {
}
