package com.fiap.roombooking.domain.notification;

/**
 * Porta de saída (output port) para entrega de notificações.
 * A implementação atual apenas loga as mensagens; trocar por SMTP, SES ou
 * um message broker exige apenas um novo adapter na infraestrutura.
 */
public interface NotificationGateway {

    void send(NotificationMessage message);
}
