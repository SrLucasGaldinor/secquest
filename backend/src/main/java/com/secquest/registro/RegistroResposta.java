package com.secquest.registro;

import com.secquest.regras.Categoria;
import java.time.Instant;
import java.time.LocalDate;

public record RegistroResposta(Long id, Long atividadeId, String atividadeNome, Categoria categoria,
        LocalDate data, int minutos, int paginas, int unidades, String nota, Instant criadoEm) {

    static RegistroResposta de(Registro r) {
        return new RegistroResposta(r.getId(), r.getAtividade().getId(), r.getAtividade().getNome(),
                r.getAtividade().getCategoria(), r.getData(), r.getMinutos(), r.getPaginas(), r.getUnidades(),
                r.getNota(), r.getCriadoEm());
    }
}
