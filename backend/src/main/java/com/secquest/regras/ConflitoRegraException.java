package com.secquest.regras;

/** A regra não permite a ação no estado atual (HTTP 409). */
public class ConflitoRegraException extends RuntimeException {

    public ConflitoRegraException(String mensagem) {
        super(mensagem);
    }
}
