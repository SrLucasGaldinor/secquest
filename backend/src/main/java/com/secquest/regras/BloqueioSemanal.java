package com.secquest.regras;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Optional;
import java.util.Set;

/** Um dia de descanso por semana, de segunda a domingo. */
public final class BloqueioSemanal {

    private BloqueioSemanal() {
    }

    /** Verdadeiro se ainda não há descanso na semana de hoje. */
    public static boolean disponivel(Set<LocalDate> descansos, LocalDate hoje) {
        LocalDate segunda = hoje.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate domingo = segunda.plusDays(6);
        return descansos.stream().noneMatch(d -> !d.isBefore(segunda) && !d.isAfter(domingo));
    }

    /** Motivo pelo qual o bloqueio não pode ser usado hoje; vazio se pode. */
    public static Optional<String> motivoDaRecusa(
            Ofensiva.Resultado ofensiva, Set<LocalDate> descansos, LocalDate hoje) {
        if (ofensiva.registrouHoje()) {
            return Optional.of("Você já registrou hoje, o bloqueio não é necessário.");
        }
        if (ofensiva.descansoHoje()) {
            return Optional.of("Hoje já é um dia de descanso.");
        }
        if (!disponivel(descansos, hoje)) {
            return Optional.of("O bloqueio desta semana já foi usado. Ele renova na segunda.");
        }
        if (ofensiva.atual() <= 0) {
            return Optional.of("Não há ofensiva para proteger.");
        }
        return Optional.empty();
    }
}
