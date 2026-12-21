package com.secquest.jogo;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Uma trava única para tudo que mexe em saldo, fila de bônus, dia perfeito e conquistas. Dois aparelhos ao
 * mesmo tempo entram em fila: o segundo só lê depois que o primeiro gravou. É um app de uma pessoa só,
 * então uma trava basta e não há como travar em ordem cruzada.
 */
@Component
public class TravaDoJogo {

    private final JdbcTemplate jdbc;

    public TravaDoJogo(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Vale até o fim da transação de quem chamou. Chame antes de qualquer leitura. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void travar() {
        jdbc.queryForObject("SELECT valor FROM app_meta WHERE chave = 'trava_loja' FOR UPDATE", String.class);
    }
}
