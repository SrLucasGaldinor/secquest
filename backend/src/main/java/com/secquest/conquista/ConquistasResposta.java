package com.secquest.conquista;

import java.time.LocalDate;
import java.util.List;

/** As duas listas já vêm na ordem de exibição. */
public record ConquistasResposta(int total, List<Item> desbloqueadas, List<Item> bloqueadas) {

    public record Item(String id, String nome, String descricao, String dificuldade, long meta, String unidade,
            String formato, long atual, int porcentagem, LocalDate desbloqueadaEm) {
    }

    public record Aviso(String id, String nome, String descricao) {
    }
}
