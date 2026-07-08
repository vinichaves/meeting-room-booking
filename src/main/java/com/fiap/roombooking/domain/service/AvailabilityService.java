package com.fiap.roombooking.domain.service;

import com.fiap.roombooking.domain.exception.BookingConflictException;
import com.fiap.roombooking.domain.model.Period;
import com.fiap.roombooking.domain.repository.BookingRepository;

import java.util.Objects;
import java.util.UUID;

/**
 * Serviço de domínio que concentra a regra de disponibilidade de sala —
 * a regra de negócio central do sistema, mantida em um único lugar.
 */
public class AvailabilityService {

    private final BookingRepository bookingRepository;

    public AvailabilityService(BookingRepository bookingRepository) {
        this.bookingRepository = Objects.requireNonNull(bookingRepository);
    }

    public boolean isAvailable(UUID roomId, Period period, UUID excludeBookingId) {
        return !bookingRepository.existsOverlapping(roomId, period, excludeBookingId);
    }

    /** @throws BookingConflictException quando a sala está ocupada no período */
    public void ensureAvailable(UUID roomId, Period period, UUID excludeBookingId) {
        if (!isAvailable(roomId, period, excludeBookingId)) {
            throw new BookingConflictException(roomId);
        }
    }
}
