package com.secquest.registro;

import com.secquest.regras.Categoria;
import com.secquest.regras.Unidade;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * atividadeUnidade permite escrever "+2 salas" na lista; é nula em Projeto. missoesCumpridas e circuitosGanhos
 * só vêm preenchidos na resposta do registro novo: é o que esta sessão fechou.
 */
public record RegistroResposta(Long id, Long atividadeId, String atividadeNome, Categoria categoria,
        Unidade atividadeUnidade, LocalDate data, int minutos, int paginas, int unidades, String nota,
        Instant criadoEm, int bonusXp, List<Categoria> missoesCumpridas, int circuitosGanhos) {

    static RegistroResposta de(Registro r) {
        return de(r, List.of(), 0);
    }

    static RegistroResposta de(Registro r, List<Categoria> missoesCumpridas, int circuitosGanhos) {
        return new RegistroResposta(r.getId(), r.getAtividade().getId(), r.getAtividade().getNome(),
                r.getAtividade().getCategoria(), r.getAtividade().getUnidade(), r.getData(), r.getMinutos(),
                r.getPaginas(), r.getUnidades(), r.getNota(), r.getCriadoEm(), r.getBonusXp(), missoesCumpridas,
                circuitosGanhos);
    }
}
