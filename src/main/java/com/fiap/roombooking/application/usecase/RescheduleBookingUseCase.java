package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.application.command.RescheduleBookingCommand;
import com.fiap.roombooking.domain.exception.NotFoundException;
import com.fiap.roombooking.domain.model.Booking;
import com.fiap.roombooking.domain.model.Period;
import com.fiap.roombooking.domain.notification.NotificationGateway;
import com.fiap.roombooking.domain.notification.NotificationMessage;
import com.fiap.roombooking.domain.repository.BookingRepository;
import com.fiap.roombooking.domain.repository.UserRepository;
import com.fiap.roombooking.domain.service.AvailabilityService;

import java.time.Clock;
import java.util.Objects;

public class RescheduleBookingUseCase {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final AvailabilityService availabilityService;
    private final NotificationGateway notificationGateway;
    private final Clock clock;

    public RescheduleBookingUseCase(BookingRepository bookingRepository,
                                    UserRepository userRepository,
                                    AvailabilityService availabilityService,
                                    NotificationGateway notificationGateway,
                                    Clock clock) {
        this.bookingRepository = Objects.requireNonNull(bookingRepository);
        this.userRepository = Objects.requireNonNull(userRepository);
        this.availabilityService = Objects.requireNonNull(availabilityService);
        this.notificationGateway = Objects.requireNonNull(notificationGateway);
        this.clock = Objects.requireNonNull(clock);
    }

    public Booking execute(RescheduleBookingCommand command) {
        Booking booking = bookingRepository.findById(command.bookingId())
                .orElseThrow(() -> new NotFoundException("Reserva", command.bookingId()));

        Period newPeriod = new Period(command.start(), command.end());
        availabilityService.ensureAvailable(booking.getRoomId(), newPeriod, booking.getId());

        booking.reschedule(newPeriod, clock);
        Booking saved = bookingRepository.save(booking);

        userRepository.findById(saved.getUserId()).ifPresent(user ->
                notificationGateway.send(new NotificationMessage(
                        user.getEmail(),
                        "Reserva reagendada",
                        "Sua reserva foi reagendada para %s - %s."
                                .formatted(newPeriod.start(), newPeriod.end()))));

        return saved;
    }
}
