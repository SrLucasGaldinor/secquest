package com.secquest.resumo;

import com.secquest.regras.Titulos;
import java.time.LocalDate;

public record ResumoResposta(LocalDate hoje, long xpTotal, int nivel, long xpNoNivel, long xpDoNivel,
        Titulos.Rank rank, OfensivaResposta ofensiva) {

    public record OfensivaResposta(int atual, int melhor, boolean registrouHoje, boolean descansoHoje,
            boolean bloqueioDisponivel, boolean podeUsarBloqueio) {
    }
}
