package com.fiap.roombooking.infrastructure.config;

import com.fiap.roombooking.application.usecase.CancelBookingUseCase;
import com.fiap.roombooking.application.usecase.CreateBookingUseCase;
import com.fiap.roombooking.application.usecase.CreateRoomUseCase;
import com.fiap.roombooking.application.usecase.CreateUserUseCase;
import com.fiap.roombooking.application.usecase.DeleteRoomUseCase;
import com.fiap.roombooking.application.usecase.DeleteUserUseCase;
import com.fiap.roombooking.application.usecase.FindAvailableRoomsUseCase;
import com.fiap.roombooking.application.usecase.ListBookingsUseCase;
import com.fiap.roombooking.application.usecase.ListRoomsUseCase;
import com.fiap.roombooking.application.usecase.ListUsersUseCase;
import com.fiap.roombooking.application.usecase.RescheduleBookingUseCase;
import com.fiap.roombooking.application.usecase.SendBookingRemindersUseCase;
import com.fiap.roombooking.application.usecase.UpdateRoomUseCase;
import com.fiap.roombooking.application.usecase.UpdateUserUseCase;
import com.fiap.roombooking.domain.notification.NotificationGateway;
import com.fiap.roombooking.domain.repository.BookingRepository;
import com.fiap.roombooking.domain.repository.RoomRepository;
import com.fiap.roombooking.domain.repository.UserRepository;
import com.fiap.roombooking.domain.service.AvailabilityService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;

/**
 * Conecta as camadas de domínio e aplicação (livres de framework) ao
 * container do Spring. Manter o wiring aqui garante que domínio e aplicação
 * tenham zero dependência de Spring e permaneçam testáveis isoladamente.
 */
@Configuration
@EnableScheduling
public class BeanConfiguration {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public AvailabilityService availabilityService(BookingRepository bookingRepository) {
        return new AvailabilityService(bookingRepository);
    }

    @Bean
    public CreateRoomUseCase createRoomUseCase(RoomRepository roomRepository) {
        return new CreateRoomUseCase(roomRepository);
    }

    @Bean
    public ListRoomsUseCase listRoomsUseCase(RoomRepository roomRepository) {
        return new ListRoomsUseCase(roomRepository);
    }

    @Bean
    public UpdateRoomUseCase updateRoomUseCase(RoomRepository roomRepository) {
        return new UpdateRoomUseCase(roomRepository);
    }

    @Bean
    public DeleteRoomUseCase deleteRoomUseCase(RoomRepository roomRepository,
                                               BookingRepository bookingRepository,
                                               Clock clock) {
        return new DeleteRoomUseCase(roomRepository, bookingRepository, clock);
    }

    @Bean
    public FindAvailableRoomsUseCase findAvailableRoomsUseCase(RoomRepository roomRepository) {
        return new FindAvailableRoomsUseCase(roomRepository);
    }

    @Bean
    public CreateBookingUseCase createBookingUseCase(BookingRepository bookingRepository,
                                                     RoomRepository roomRepository,
                                                     UserRepository userRepository,
                                                     AvailabilityService availabilityService,
                                                     NotificationGateway notificationGateway,
                                                     Clock clock) {
        return new CreateBookingUseCase(bookingRepository, roomRepository, userRepository,
                availabilityService, notificationGateway, clock);
    }

    @Bean
    public RescheduleBookingUseCase rescheduleBookingUseCase(BookingRepository bookingRepository,
                                                             UserRepository userRepository,
                                                             AvailabilityService availabilityService,
                                                             NotificationGateway notificationGateway,
                                                             Clock clock) {
        return new RescheduleBookingUseCase(bookingRepository, userRepository,
                availabilityService, notificationGateway, clock);
    }

    @Bean
    public CancelBookingUseCase cancelBookingUseCase(BookingRepository bookingRepository,
                                                     UserRepository userRepository,
                                                     NotificationGateway notificationGateway) {
        return new CancelBookingUseCase(bookingRepository, userRepository, notificationGateway);
    }

    @Bean
    public ListBookingsUseCase listBookingsUseCase(BookingRepository bookingRepository) {
        return new ListBookingsUseCase(bookingRepository);
    }

    @Bean
    public SendBookingRemindersUseCase sendBookingRemindersUseCase(
            BookingRepository bookingRepository,
            RoomRepository roomRepository,
            UserRepository userRepository,
            NotificationGateway notificationGateway,
            Clock clock,
            @Value("${booking.reminders.window-minutes:30}") int windowMinutes) {
        return new SendBookingRemindersUseCase(bookingRepository, roomRepository,
                userRepository, notificationGateway, clock, windowMinutes);
    }

    @Bean
    public CreateUserUseCase createUserUseCase(UserRepository userRepository) {
        return new CreateUserUseCase(userRepository);
    }

    @Bean
    public ListUsersUseCase listUsersUseCase(UserRepository userRepository) {
        return new ListUsersUseCase(userRepository);
    }

    @Bean
    public UpdateUserUseCase updateUserUseCase(UserRepository userRepository) {
        return new UpdateUserUseCase(userRepository);
    }

    @Bean
    public DeleteUserUseCase deleteUserUseCase(UserRepository userRepository,
                                               BookingRepository bookingRepository,
                                               Clock clock) {
        return new DeleteUserUseCase(userRepository, bookingRepository, clock);
    }
}
