package com.fiap.roombooking.domain.model;

import com.fiap.roombooking.domain.exception.InvalidPeriodException;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Value Object que representa um intervalo de tempo. Imutável e autovalidado:
 * uma instância nunca pode existir em estado inválido.
 */
public record Period(LocalDateTime start, LocalDateTime end) {

    public Period {
        if (start == null || end == null) {
            throw new InvalidPeriodException("Início e fim devem ser informados");
        }
        if (!start.isBefore(end)) {
            throw new InvalidPeriodException("O início deve ser anterior ao fim");
        }
    }

    /**
     * Dois períodos se sobrepõem quando cada um começa antes do outro terminar.
     * Limites encostados (end == other.start) NÃO contam como sobreposição.
     */
    public boolean overlaps(Period other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }

    public Duration duration() {
        return Duration.between(start, end);
    }
}
