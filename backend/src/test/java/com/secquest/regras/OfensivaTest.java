package com.secquest.regras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class OfensivaTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 16);

    /** Cada número é "quantos dias antes de hoje". */
    private static Set<LocalDate> dias(int... atras) {
        return Arrays.stream(atras).mapToObj(HOJE::minusDays).collect(Collectors.toSet());
    }

    private static Ofensiva.Resultado calcular(Set<LocalDate> registros, Set<LocalDate> descansos) {
        return Ofensiva.calcular(registros, descansos, HOJE);
    }

    @Test
    void semRegistros() {
        assertEquals(new Ofensiva.Resultado(0, 0, false, false), calcular(dias(), dias()));
    }

    @Test
    void registrouHojeEDoisDiasAntes() {
        assertEquals(new Ofensiva.Resultado(3, 3, true, false), calcular(dias(0, 1, 2), dias()));
    }

    @Test
    void emRiscoContaAPartirDeOntem() {
        assertEquals(new Ofensiva.Resultado(2, 2, false, false), calcular(dias(1, 2), dias()));
    }

    @Test
    void zeraSemHojeNemOntem() {
        assertEquals(0, calcular(dias(2, 3), dias()).atual());
    }

    @Test
    void descansoHojeMantem() {
        assertEquals(new Ofensiva.Resultado(2, 2, false, true), calcular(dias(1, 2), dias(0)));
    }

    @Test
    void descansoNoMeioMantemMasNaoSoma() {
        assertEquals(3, calcular(dias(0, 1, 3), dias(2)).atual());
    }

    @Test
    void lacunaDeUmDiaCorta() {
        assertEquals(2, calcular(dias(0, 1, 3, 4, 5), dias()).atual());
    }

    @Test
    void registroNoMesmoDiaDoDescansoVale() {
        Ofensiva.Resultado r = calcular(dias(0, 1), dias(0));
        assertTrue(r.registrouHoje());
        assertFalse(r.descansoHoje());
        assertEquals(2, r.atual());
    }

    @Test
    void melhorOfensivaComDuasSequenciasUmaComDescanso() {
        // Sequência antiga: 4 registros com um descanso no meio. Sequência atual: 2 registros.
        Ofensiva.Resultado r = calcular(dias(0, 1, 10, 11, 13, 14), dias(12));
        assertEquals(2, r.atual());
        assertEquals(4, r.melhor());
    }
}
