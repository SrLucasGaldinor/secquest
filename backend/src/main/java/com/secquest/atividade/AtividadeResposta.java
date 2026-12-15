package com.secquest.atividade;

import com.secquest.regras.Categoria;
import com.secquest.regras.Unidade;
import java.time.Instant;

public record AtividadeResposta(Long id, Categoria categoria, String nome, Unidade unidade, Integer total,
        int feito, Integer estimativaMinutos, boolean concluida, Instant criadaEm, Instant concluidaEm,
        long minutosRegistrados) {

    static AtividadeResposta de(Atividade a, long minutosRegistrados) {
        return new AtividadeResposta(a.getId(), a.getCategoria(), a.getNome(), a.getUnidade(), a.getTotal(),
                a.getFeito(), a.getEstimativaMinutos(), a.isConcluida(), a.getCriadaEm(), a.getConcluidaEm(),
                minutosRegistrados);
    }
}
