package com.secquest.registro;

import com.secquest.regras.Categoria;
import com.secquest.regras.Unidade;
import java.time.Instant;
import java.time.LocalDate;

/** atividadeUnidade permite escrever "+2 salas" na lista; é nula em Projeto. */
public record RegistroResposta(Long id, Long atividadeId, String atividadeNome, Categoria categoria,
        Unidade atividadeUnidade, LocalDate data, int minutos, int paginas, int unidades, String nota, Instant criadoEm) {

    static RegistroResposta de(Registro r) {
        return new RegistroResposta(r.getId(), r.getAtividade().getId(), r.getAtividade().getNome(),
                r.getAtividade().getCategoria(), r.getAtividade().getUnidade(), r.getData(), r.getMinutos(), r.getPaginas(), r.getUnidades(),
                r.getNota(), r.getCriadoEm());
    }
}
