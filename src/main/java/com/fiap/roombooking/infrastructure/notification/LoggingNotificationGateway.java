package com.fiap.roombooking.infrastructure.notification;

import com.fiap.roombooking.domain.notification.NotificationGateway;
import com.fiap.roombooking.domain.notification.NotificationMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Adapter de desenvolvimento que loga as notificações em vez de enviar emails.
 * Em produção, basta substituir por um adapter SMTP/SES/fila — nenhuma outra
 * camada precisa mudar (Inversão de Dependência).
 */
@Component
public class LoggingNotificationGateway implements NotificationGateway {

    private static final Logger log = LoggerFactory.getLogger(LoggingNotificationGateway.class);

    @Override
    public void send(NotificationMessage message) {
        log.info("[NOTIFICATION] to={} subject='{}' body='{}'",
                message.recipientEmail(), message.subject(), message.body());
    }
}
