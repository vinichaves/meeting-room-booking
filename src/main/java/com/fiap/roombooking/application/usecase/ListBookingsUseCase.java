package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.domain.exception.NotFoundException;
import com.fiap.roombooking.domain.model.Booking;
import com.fiap.roombooking.domain.repository.BookingRepository;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ListBookingsUseCase {

    private final BookingRepository bookingRepository;

    public ListBookingsUseCase(BookingRepository bookingRepository) {
        this.bookingRepository = Objects.requireNonNull(bookingRepository);
    }

    /** @param userId filtro opcional; quando null retorna todas as reservas (visão admin) */
    public List<Booking> execute(UUID userId) {
        return userId == null
                ? bookingRepository.findAll()
                : bookingRepository.findByUserId(userId);
    }

    public Booking findById(UUID bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Reserva", bookingId));
    }
}
