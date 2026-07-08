package com.fiap.roombooking.interfaces.rest.dto;

import com.fiap.roombooking.domain.model.Booking;
import com.fiap.roombooking.domain.model.BookingStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record BookingResponse(
        UUID id,
        UUID roomId,
        UUID userId,
        LocalDateTime start,
        LocalDateTime end,
        BookingStatus status,
        LocalDateTime createdAt) {

    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getRoomId(),
                booking.getUserId(),
                booking.getPeriod().start(),
                booking.getPeriod().end(),
                booking.getStatus(),
                booking.getCreatedAt());
    }
}
