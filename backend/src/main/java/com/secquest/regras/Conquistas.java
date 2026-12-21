package com.secquest.regras;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeMap;

/** As métricas do histórico que alimentam as 50 conquistas (achMetrics do protótipo, com as mesmas chaves). */
public final class Conquistas {

    /** Tudo o que as métricas olham. concluidas é a quantidade de atividades concluídas por categoria. */
    public record Historico(List<Sessao> sessoes, Set<LocalDate> descansos, Set<String> badges,
            Map<Categoria, Long> concluidas) {
    }

    /** atual é limitado à meta; porcentagem é arredondada como no protótipo. */
    public record Progresso(long atual, int porcentagem) {
    }

    private Conquistas() {
    }

    public static Map<String, Long> metricas(Historico historico, LocalDate hoje) {
        long maiorSessao = 0;
        long estudo = 0;
        long leitura = 0;
        long projeto = 0;
        long paginas = 0;
        long xp = 0;
        TreeMap<LocalDate, long[]> dias = new TreeMap<>(); // {minutos, categorias em bits}
        for (Sessao s : historico.sessoes()) {
            maiorSessao = Math.max(maiorSessao, s.minutos());
            switch (s.categoria()) {
                case ESTUDO -> estudo += s.minutos();
                case LEITURA -> leitura += s.minutos();
                case PROJETO -> projeto += s.minutos();
            }
            paginas += s.paginas();
            xp += Xp.deMinutos(s.minutos()) + s.bonus();
            long[] dia = dias.computeIfAbsent(s.data(), d -> new long[2]);
            dia[0] += s.minutos();
            dia[1] |= 1L << s.categoria().ordinal();
        }
        long maiorDia = 0;
        long multi = 0;
        long reboots = 0;
        LocalDate anterior = null;
        for (var entrada : dias.entrySet()) {
            maiorDia = Math.max(maiorDia, entrada.getValue()[0]);
            if (entrada.getValue()[1] == (1L << Categoria.values().length) - 1) {
                multi++;
            }
            // Reboot: 7 dias ou mais parado entre dois dias com registro.
            if (anterior != null && ChronoUnit.DAYS.between(anterior, entrada.getKey()) - 1 >= 7) {
                reboots++;
            }
            anterior = entrada.getKey();
        }
        SortedSet<LocalDate> perfeitos = DiaPerfeito.datas(historico.sessoes());
        long finEstudo = historico.concluidas().getOrDefault(Categoria.ESTUDO, 0L);
        long finLeitura = historico.concluidas().getOrDefault(Categoria.LEITURA, 0L);
        long finProjeto = historico.concluidas().getOrDefault(Categoria.PROJETO, 0L);

        Map<String, Long> m = new LinkedHashMap<>();
        m.put("sessions", (long) historico.sessoes().size());
        m.put("maxSess", maiorSessao);
        m.put("best", (long) Ofensiva.calcular(dias.keySet(), historico.descansos(), hoje).melhor());
        m.put("estudoMin", estudo);
        m.put("leituraMin", leitura);
        m.put("projetoMin", projeto);
        m.put("totalMin", estudo + leitura + projeto);
        m.put("pages", paginas);
        m.put("dayMax", maiorDia);
        m.put("multi", multi);
        m.put("reboots", reboots);
        m.put("finEstudo", finEstudo);
        m.put("finLeitura", finLeitura);
        m.put("finProjeto", finProjeto);
        m.put("killChain", Math.min(finEstudo, Math.min(finLeitura, finProjeto)));
        m.put("perfect", (long) perfeitos.size());
        m.put("perfectRun", (long) DiaPerfeito.maiorSequencia(perfeitos));
        m.put("rest", (long) historico.descansos().size());
        m.put("level", (long) Xp.calcular(xp).nivel());
        m.put("hats", (long) historico.badges().size());
        m.put("black", historico.badges().contains("black") ? 1L : 0L);
        return m;
    }

    /** As conquistas cuja meta o histórico já alcançou, na ordem do catálogo. */
    public static List<String> alcancadas(Map<String, Long> metricas) {
        return Catalogo.CONQUISTAS.stream()
                .filter(c -> metricas.get(c.metrica()) >= c.meta())
                .map(Catalogo.Conquista::id)
                .toList();
    }

    public static Progresso progresso(Catalogo.Conquista conquista, Map<String, Long> metricas) {
        long atual = Math.min(metricas.get(conquista.metrica()), conquista.meta());
        return new Progresso(atual, (int) Math.round(100.0 * atual / conquista.meta()));
    }
}
