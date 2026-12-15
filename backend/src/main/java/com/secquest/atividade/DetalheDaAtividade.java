package com.secquest.atividade;

import java.time.LocalDate;
import java.util.List;

/** A atividade e as 6 sessões mais recentes, para o modal da tela. */
public record DetalheDaAtividade(AtividadeResposta atividade, List<Sessao> sessoesRecentes) {

    public record Sessao(Long id, LocalDate data, int minutos, int unidades, int paginas, String nota) {
    }
}
