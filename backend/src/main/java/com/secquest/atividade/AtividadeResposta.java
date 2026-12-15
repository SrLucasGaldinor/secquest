package com.secquest.atividade;

import com.secquest.regras.Categoria;
import com.secquest.regras.Unidade;
import java.time.Instant;
import java.time.LocalDate;

/** sessoes e ultimaSessao vêm de uma consulta agregada; ultimaSessao é nula enquanto não há sessão. */
public record AtividadeResposta(Long id, Categoria categoria, String nome, Unidade unidade, Integer total,
        int feito, Integer estimativaMinutos, boolean concluida, Instant criadaEm, Instant concluidaEm,
        long minutosRegistrados, long sessoes, LocalDate ultimaSessao) {

    static AtividadeResposta de(Atividade a, long minutosRegistrados, long sessoes, LocalDate ultimaSessao) {
        return new AtividadeResposta(a.getId(), a.getCategoria(), a.getNome(), a.getUnidade(), a.getTotal(),
                a.getFeito(), a.getEstimativaMinutos(), a.isConcluida(), a.getCriadaEm(), a.getConcluidaEm(),
                minutosRegistrados, sessoes, ultimaSessao);
    }

    static AtividadeResposta semSessoes(Atividade a) {
        return de(a, 0, 0, null);
    }
}
