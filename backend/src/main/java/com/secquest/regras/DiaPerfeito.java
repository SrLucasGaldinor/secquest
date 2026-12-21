package com.secquest.regras;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** Um dia é perfeito quando as 3 categorias atingem a meta sorteada para ele. */
public final class DiaPerfeito {

    private DiaPerfeito() {
    }

    /** Quanto as sessões de UM dia já contam para a missão da categoria (minutos, ou páginas). */
    public static int atual(List<Sessao> doDia, Missoes.DoDia missoes, Categoria categoria) {
        boolean paginas = missoes.meta(categoria).tipo() == Missoes.Tipo.PAGINAS;
        return doDia.stream()
                .filter(s -> s.categoria() == categoria)
                .mapToInt(s -> paginas ? s.paginas() : s.minutos())
                .sum();
    }

    public static boolean cumprida(List<Sessao> doDia, Missoes.DoDia missoes, Categoria categoria) {
        return atual(doDia, missoes, categoria) >= missoes.meta(categoria).meta();
    }

    public static boolean perfeito(List<Sessao> doDia, Missoes.DoDia missoes) {
        for (Categoria categoria : Categoria.values()) {
            if (!cumprida(doDia, missoes, categoria)) {
                return false;
            }
        }
        return true;
    }

    /** Os dias perfeitos de um histórico, em ordem. */
    public static SortedSet<LocalDate> datas(List<Sessao> sessoes) {
        Map<LocalDate, List<Sessao>> porDia = sessoes.stream()
                .collect(Collectors.groupingBy(Sessao::data, TreeMap::new, Collectors.toList()));
        SortedSet<LocalDate> perfeitos = new TreeSet<>();
        porDia.forEach((data, doDia) -> {
            if (perfeito(doDia, Missoes.doDia(data))) {
                perfeitos.add(data);
            }
        });
        return perfeitos;
    }

    public static int circuitosGanhos(SortedSet<LocalDate> perfeitos) {
        return perfeitos.stream().mapToInt(data -> Missoes.doDia(data).circuitos()).sum();
    }

    public static int maiorSequencia(SortedSet<LocalDate> perfeitos) {
        int maior = 0;
        int corrida = 0;
        LocalDate anterior = null;
        for (LocalDate dia : perfeitos) {
            corrida = anterior != null && anterior.plusDays(1).equals(dia) ? corrida + 1 : 1;
            maior = Math.max(maior, corrida);
            anterior = dia;
        }
        return maior;
    }
}
