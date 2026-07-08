package com.fiap.roombooking.application.usecase;

import com.fiap.roombooking.domain.model.Booking;
import com.fiap.roombooking.domain.notification.NotificationGateway;
import com.fiap.roombooking.domain.notification.NotificationMessage;
import com.fiap.roombooking.domain.repository.BookingRepository;
import com.fiap.roombooking.domain.repository.RoomRepository;
import com.fiap.roombooking.domain.repository.UserRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Envia lembrete aos usuários cujas reservas confirmadas começam dentro da
 * janela configurada. Cada reserva é lembrada apenas uma vez (idempotente),
 * e o reagendamento zera a flag para o novo horário receber seu próprio lembrete.
 */
public class SendBookingRemindersUseCase {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final NotificationGateway notificationGateway;
    private final Clock clock;
    private final int windowMinutes;

    public SendBookingRemindersUseCase(BookingRepository bookingRepository,
                                       RoomRepository roomRepository,
                                       UserRepository userRepository,
                                       NotificationGateway notificationGateway,
                                       Clock clock,
                                       int windowMinutes) {
        this.bookingRepository = Objects.requireNonNull(bookingRepository);
        this.roomRepository = Objects.requireNonNull(roomRepository);
        this.userRepository = Objects.requireNonNull(userRepository);
        this.notificationGateway = Objects.requireNonNull(notificationGateway);
        this.clock = Objects.requireNonNull(clock);
        if (windowMinutes <= 0) {
            throw new IllegalArgumentException("windowMinutes must be greater than zero");
        }
        this.windowMinutes = windowMinutes;
    }

    /** @return quantos lembretes foram enviados */
    public int execute() {
        LocalDateTime now = LocalDateTime.now(clock);
        List<Booking> pending =
                bookingRepository.findPendingReminders(now, now.plusMinutes(windowMinutes));

        pending.forEach(this::remind);
        return pending.size();
    }

    private void remind(Booking booking) {
        String roomName = roomRepository.findById(booking.getRoomId())
                .map(room -> room.getName())
                .orElse("sala desconhecida");

        userRepository.findById(booking.getUserId()).ifPresent(user ->
                notificationGateway.send(new NotificationMessage(
                        user.getEmail(),
                        "Lembrete de reserva",
                        "Lembrete: sua reserva da sala '%s' começa às %s."
                                .formatted(roomName, booking.getPeriod().start()))));

        booking.markReminderSent();
        bookingRepository.save(booking);
    }
}
