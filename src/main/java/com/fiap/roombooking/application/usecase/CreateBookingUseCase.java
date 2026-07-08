package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.application.command.CreateBookingCommand;
import com.fiap.roombooking.domain.exception.NotFoundException;
import com.fiap.roombooking.domain.model.Booking;
import com.fiap.roombooking.domain.model.Period;
import com.fiap.roombooking.domain.model.Room;
import com.fiap.roombooking.domain.model.User;
import com.fiap.roombooking.domain.notification.NotificationGateway;
import com.fiap.roombooking.domain.notification.NotificationMessage;
import com.fiap.roombooking.domain.repository.BookingRepository;
import com.fiap.roombooking.domain.repository.RoomRepository;
import com.fiap.roombooking.domain.repository.UserRepository;
import com.fiap.roombooking.domain.service.AvailabilityService;

import java.time.Clock;
import java.util.Objects;

public class CreateBookingUseCase {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final AvailabilityService availabilityService;
    private final NotificationGateway notificationGateway;
    private final Clock clock;

    public CreateBookingUseCase(BookingRepository bookingRepository,
                                RoomRepository roomRepository,
                                UserRepository userRepository,
                                AvailabilityService availabilityService,
                                NotificationGateway notificationGateway,
                                Clock clock) {
        this.bookingRepository = Objects.requireNonNull(bookingRepository);
        this.roomRepository = Objects.requireNonNull(roomRepository);
        this.userRepository = Objects.requireNonNull(userRepository);
        this.availabilityService = Objects.requireNonNull(availabilityService);
        this.notificationGateway = Objects.requireNonNull(notificationGateway);
        this.clock = Objects.requireNonNull(clock);
    }

    public Booking execute(CreateBookingCommand command) {
        Room room = roomRepository.findById(command.roomId())
                .orElseThrow(() -> new NotFoundException("Sala", command.roomId()));
        User user = userRepository.findById(command.userId())
                .orElseThrow(() -> new NotFoundException("Usuário", command.userId()));

        Period period = new Period(command.start(), command.end());
        availabilityService.ensureAvailable(room.getId(), period, null);

        Booking booking = bookingRepository.save(
                Booking.create(room.getId(), user.getId(), period, clock));

        notificationGateway.send(new NotificationMessage(
                user.getEmail(),
                "Reserva confirmada",
                "Sua reserva da sala '%s' de %s até %s foi confirmada."
                        .formatted(room.getName(), period.start(), period.end())));

        return booking;
    }
}
