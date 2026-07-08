package com.fiap.roombooking.application.command;

import java.time.LocalDateTime;
import java.util.UUID;

public record RescheduleBookingCommand(UUID bookingId, LocalDateTime start, LocalDateTime end) {
}
