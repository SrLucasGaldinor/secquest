package com.secquest.resumo;

import com.secquest.regras.Semana;
import com.secquest.regras.Titulos;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Tudo que o cabeçalho, as Missões e o Perfil mostram. {@code fimDoDia} é o instante em que o dia do app
 * termina (meia-noite em São Paulo), para a contagem regressiva da ofensiva não depender do relógio do aparelho.
 */
public record ResumoResposta(LocalDate hoje, Instant fimDoDia, int xpPorMinuto, long minutosHoje, long xpTotal, int nivel,
        long xpNoNivel, long xpDoNivel, Titulos.Rank rank, OfensivaResposta ofensiva, SemanaResposta semana,
        TotaisResposta totais) {

    public record OfensivaResposta(int atual, int melhor, boolean registrouHoje, boolean descansoHoje,
            boolean bloqueioDisponivel, boolean podeUsarBloqueio) {
    }

    /** Os 7 dias da semana atual (segunda a domingo) e o tempo registrado nela. */
    public record SemanaResposta(List<Semana.Dia> dias, long minutos) {
    }

    /**
     * Tempo acumulado por categoria (a tela divide por 1000 horas para as barras dos atributos),
     * dias com registro e o primeiro dia com registro ou descanso (limite do calendário).
     */
    public record TotaisResposta(long minutosTotal, long minutosEstudo, long minutosLeitura, long minutosProjeto,
            long diasComRegistro, LocalDate primeiroDia) {
    }
}
