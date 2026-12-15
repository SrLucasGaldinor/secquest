package com.secquest.regras;

import java.time.LocalDate;
import java.util.Set;
import java.util.TreeSet;

/** Sequência de dias com registro. Dia de descanso mantém a sequência, mas não soma. */
public final class Ofensiva {

    public record Resultado(int atual, int melhor, boolean registrouHoje, boolean descansoHoje) {
    }

    private Ofensiva() {
    }

    public static Resultado calcular(Set<LocalDate> registros, Set<LocalDate> descansos, LocalDate hoje) {
        boolean registrouHoje = registros.contains(hoje);
        boolean descansoHoje = !registrouHoje && descansos.contains(hoje);
        return new Resultado(
                atual(registros, descansos, registrouHoje || descansoHoje ? hoje : hoje.minusDays(1)),
                melhor(registros, descansos),
                registrouHoje,
                descansoHoje);
    }

    private static int atual(Set<LocalDate> registros, Set<LocalDate> descansos, LocalDate inicio) {
        int contagem = 0;
        for (LocalDate dia = inicio; registros.contains(dia) || descansos.contains(dia); dia = dia.minusDays(1)) {
            if (registros.contains(dia)) {
                contagem++;
            }
        }
        return contagem;
    }

    private static int melhor(Set<LocalDate> registros, Set<LocalDate> descansos) {
        TreeSet<LocalDate> dias = new TreeSet<>(registros);
        dias.addAll(descansos);

        int melhor = 0;
        int corrida = 0;
        LocalDate anterior = null;
        for (LocalDate dia : dias) {
            if (anterior == null || !anterior.plusDays(1).equals(dia)) {
                corrida = 0;
            }
            if (registros.contains(dia)) {
                corrida++;
            }
            melhor = Math.max(melhor, corrida);
            anterior = dia;
        }
        return melhor;
    }
}
