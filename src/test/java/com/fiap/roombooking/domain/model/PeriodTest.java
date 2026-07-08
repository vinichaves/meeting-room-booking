package com.fiap.roombooking.domain.model;

import com.fiap.roombooking.domain.exception.InvalidPeriodException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PeriodTest {

    private static final LocalDateTime BASE = LocalDateTime.of(2026, 7, 10, 10, 0);

    @Test
    @DisplayName("deve criar um período válido")
    void shouldCreateValidPeriod() {
        Period period = new Period(BASE, BASE.plusHours(1));

        assertThat(period.start()).isEqualTo(BASE);
        assertThat(period.end()).isEqualTo(BASE.plusHours(1));
        assertThat(period.duration().toMinutes()).isEqualTo(60);
    }

    @Test
    @DisplayName("deve rejeitar início ou fim nulos")
    void shouldRejectNulls() {
        assertThatThrownBy(() -> new Period(null, BASE))
                .isInstanceOf(InvalidPeriodException.class);
        assertThatThrownBy(() -> new Period(BASE, null))
                .isInstanceOf(InvalidPeriodException.class);
    }

    @Test
    @DisplayName("deve rejeitar início igual ou posterior ao fim")
    void shouldRejectInvertedPeriod() {
        assertThatThrownBy(() -> new Period(BASE, BASE))
                .isInstanceOf(InvalidPeriodException.class);
        assertThatThrownBy(() -> new Period(BASE.plusHours(2), BASE))
                .isInstanceOf(InvalidPeriodException.class);
    }

    @Test
    @DisplayName("deve detectar períodos sobrepostos")
    void shouldDetectOverlap() {
        Period period = new Period(BASE, BASE.plusHours(2));

        assertThat(period.overlaps(new Period(BASE.plusHours(1), BASE.plusHours(3)))).isTrue();
        assertThat(period.overlaps(new Period(BASE.minusHours(1), BASE.plusHours(1)))).isTrue();
        assertThat(period.overlaps(new Period(BASE.plusMinutes(30), BASE.plusMinutes(90)))).isTrue();
        assertThat(period.overlaps(new Period(BASE.minusHours(1), BASE.plusHours(3)))).isTrue();
    }

    @Test
    @DisplayName("não deve considerar limites encostados como sobreposição")
    void shouldNotOverlapWhenTouching() {
        Period period = new Period(BASE, BASE.plusHours(2));

        assertThat(period.overlaps(new Period(BASE.plusHours(2), BASE.plusHours(3)))).isFalse();
        assertThat(period.overlaps(new Period(BASE.minusHours(1), BASE))).isFalse();
    }
}
