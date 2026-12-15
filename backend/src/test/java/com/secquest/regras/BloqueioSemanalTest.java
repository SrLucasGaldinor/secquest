package com.secquest.regras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Test;

class BloqueioSemanalTest {

    private static final LocalDate DOMINGO = LocalDate.of(2026, 12, 13);
    private static final LocalDate SEGUNDA = LocalDate.of(2026, 12, 14);
    private static final LocalDate QUARTA = LocalDate.of(2026, 12, 16);

    private static boolean liberado(Set<LocalDate> registros, Set<LocalDate> descansos, LocalDate hoje) {
        return BloqueioSemanal
                .motivoDaRecusa(Ofensiva.calcular(registros, descansos, hoje), descansos, hoje)
                .isEmpty();
    }

    @Test
    void liberadoComOfensivaEmRisco() {
        assertTrue(liberado(Set.of(QUARTA.minusDays(1)), Set.of(), QUARTA));
    }

    @Test
    void negadoComOfensivaZero() {
        assertFalse(liberado(Set.of(), Set.of(), QUARTA));
    }

    @Test
    void negadoComRegistroHoje() {
        assertFalse(liberado(Set.of(QUARTA, QUARTA.minusDays(1)), Set.of(), QUARTA));
    }

    @Test
    void negadoComDescansoHoje() {
        assertFalse(liberado(Set.of(QUARTA.minusDays(1)), Set.of(QUARTA), QUARTA));
    }

    @Test
    void negadoComDescansoJaUsadoNaSemana() {
        assertFalse(liberado(Set.of(QUARTA.minusDays(1)), Set.of(SEGUNDA), QUARTA));
    }

    @Test
    void liberadoNaSegundaDepoisDeUsarNaSemanaAnterior() {
        LocalDate sextaAnterior = SEGUNDA.minusDays(3);
        assertTrue(liberado(Set.of(SEGUNDA.minusDays(1)), Set.of(sextaAnterior), SEGUNDA));
    }

    @Test
    void renovaNaViradaDeDomingoParaSegunda() {
        Set<LocalDate> usadoNoSabado = Set.of(DOMINGO.minusDays(1));
        assertFalse(BloqueioSemanal.disponivel(usadoNoSabado, DOMINGO));
        assertTrue(BloqueioSemanal.disponivel(usadoNoSabado, SEGUNDA));
        assertFalse(BloqueioSemanal.disponivel(Set.of(DOMINGO), DOMINGO));
        assertEquals(true, BloqueioSemanal.disponivel(Set.of(DOMINGO), SEGUNDA));
    }
}
