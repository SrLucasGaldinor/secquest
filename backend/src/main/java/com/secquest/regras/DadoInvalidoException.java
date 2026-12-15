package com.secquest.regras;

/** Dado enviado não respeita uma regra (HTTP 400). */
public class DadoInvalidoException extends RuntimeException {

    public DadoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
