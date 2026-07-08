package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.domain.exception.NotFoundException;
import com.fiap.roombooking.domain.model.Booking;
import com.fiap.roombooking.domain.notification.NotificationGateway;
import com.fiap.roombooking.domain.notification.NotificationMessage;
import com.fiap.roombooking.domain.repository.BookingRepository;
import com.fiap.roombooking.domain.repository.UserRepository;

import java.util.Objects;
import java.util.UUID;

public class CancelBookingUseCase {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final NotificationGateway notificationGateway;

    public CancelBookingUseCase(BookingRepository bookingRepository,
                                UserRepository userRepository,
                                NotificationGateway notificationGateway) {
        this.bookingRepository = Objects.requireNonNull(bookingRepository);
        this.userRepository = Objects.requireNonNull(userRepository);
        this.notificationGateway = Objects.requireNonNull(notificationGateway);
    }

    public void execute(UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Reserva", bookingId));

        booking.cancel();
        bookingRepository.save(booking);

        userRepository.findById(booking.getUserId()).ifPresent(user ->
                notificationGateway.send(new NotificationMessage(
                        user.getEmail(),
                        "Reserva cancelada",
                        "Sua reserva de %s até %s foi cancelada."
                                .formatted(booking.getPeriod().start(), booking.getPeriod().end()))));
    }
}
