package com.fiap.roombooking.domain.notification;

/**
 * Value Object que descreve uma notificação a ser entregue a um usuário.
 */
public record NotificationMessage(String recipientEmail, String subject, String body) {
}
