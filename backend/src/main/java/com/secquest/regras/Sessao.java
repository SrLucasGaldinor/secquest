package com.secquest.regras;

import java.time.LocalDate;

/** Uma sessão registrada, só com o que as regras usam. bonus é o XP extra da Loja (não conta como tempo). */
public record Sessao(LocalDate data, Categoria categoria, int minutos, int paginas, int bonus) {
}
