package com.fiap.roombooking.infrastructure.scheduler;

import com.fiap.roombooking.application.usecase.SendBookingRemindersUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Dispara periodicamente o caso de uso de lembretes. Agendamento é uma
 * preocupação de infraestrutura, então o timer vive aqui enquanto a
 * lógica de negócio fica na camada de aplicação.
 */
@Component
@Profile("!test")
public class BookingReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(BookingReminderScheduler.class);

    private final SendBookingRemindersUseCase sendBookingReminders;

    public BookingReminderScheduler(SendBookingRemindersUseCase sendBookingReminders) {
        this.sendBookingReminders = sendBookingReminders;
    }

    @Scheduled(fixedRateString = "${booking.reminders.check-interval-ms:60000}")
    public void run() {
        int sent = sendBookingReminders.execute();
        if (sent > 0) {
            log.info("Sent {} booking reminder(s)", sent);
        }
    }
}
