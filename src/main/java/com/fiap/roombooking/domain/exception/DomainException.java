package com.fiap.roombooking.domain.exception;

/**
 * Exceção base para todas as violações de regra de negócio da camada de domínio.
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
