package com.secquest.regras;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.secquest.config.ClockConfig;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ViradaDeDiaTest {

    private static LocalDate hojeEm(String instanteUtc) {
        return LocalDate.now(Clock.fixed(Instant.parse(instanteUtc), ClockConfig.FUSO_DO_APP));
    }

    @Test
    void as2330DeSaoPauloAindaEODiaAnterior() {
        assertEquals(LocalDate.of(2026, 12, 14), hojeEm("2026-12-15T02:30:00Z"));
    }

    @Test
    void aMeiaNoiteDeSaoPauloJaEODiaSeguinte() {
        assertEquals(LocalDate.of(2026, 12, 15), hojeEm("2026-12-15T03:00:00Z"));
    }
}
