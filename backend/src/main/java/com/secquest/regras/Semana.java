package com.secquest.regras;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

/** A semana do app vai de segunda a domingo. */
public final class Semana {

    /** Um dia da semana. Descanso só conta quando não houve registro no dia. */
    public record Dia(LocalDate data, boolean registrou, boolean descanso) {
    }

    private Semana() {
    }

    public static LocalDate segunda(LocalDate dia) {
        return dia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** Os 7 dias da semana de {@code hoje}, de segunda a domingo. */
    public static List<Dia> dias(LocalDate hoje, Set<LocalDate> registros, Set<LocalDate> descansos) {
        LocalDate segunda = segunda(hoje);
        return IntStream.range(0, 7)
                .mapToObj(segunda::plusDays)
                .map(dia -> {
                    boolean registrou = registros.contains(dia);
                    return new Dia(dia, registrou, !registrou && descansos.contains(dia));
                })
                .toList();
    }
}
