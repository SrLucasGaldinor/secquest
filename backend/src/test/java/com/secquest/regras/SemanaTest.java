package com.secquest.regras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SemanaTest {

    private static final LocalDate QUARTA = LocalDate.of(2026, 12, 16);

    @Test
    void vaiDeSegundaADomingoEmQualquerDiaDaSemana() {
        for (int dia = 14; dia <= 20; dia++) {
            List<Semana.Dia> dias = Semana.dias(LocalDate.of(2026, 12, dia), Set.of(), Set.of());
            assertEquals(LocalDate.of(2026, 12, 14), dias.get(0).data());
            assertEquals(LocalDate.of(2026, 12, 20), dias.get(6).data());
            assertEquals(7, dias.size());
        }
        assertEquals(LocalDate.of(2026, 12, 14), Semana.segunda(LocalDate.of(2026, 12, 14)));
        assertEquals(LocalDate.of(2026, 12, 14), Semana.segunda(LocalDate.of(2026, 12, 20)));
    }

    @Test
    void marcaRegistroEDescansoSemMisturar() {
        Set<LocalDate> registros = Set.of(LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 16));
        // O dia 16 tem registro e descanso: o registro vence, o descanso não conta.
        Set<LocalDate> descansos = Set.of(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 16));
        List<Semana.Dia> dias = Semana.dias(QUARTA, registros, descansos);

        assertTrue(dias.get(0).registrou());
        assertFalse(dias.get(0).descanso());
        assertFalse(dias.get(1).registrou());
        assertTrue(dias.get(1).descanso());
        assertTrue(dias.get(2).registrou());
        assertFalse(dias.get(2).descanso());
        assertFalse(dias.get(3).registrou());
        assertFalse(dias.get(3).descanso());
    }

    @Test
    void domingoPertenceASemanaQueTerminaNele() {
        assertEquals(LocalDate.of(2026, 12, 7), Semana.segunda(LocalDate.of(2026, 12, 13)));
    }
}
