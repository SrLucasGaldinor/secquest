package com.secquest.regras;

/** Validação dos campos de texto. */
public final class Textos {

    public static final int MAXIMO_NOME = 100;
    public static final int MAXIMO_NOTA = 200;

    private Textos() {
    }

    /** Nome obrigatório, sem espaços nas pontas. */
    public static String nome(String nome) {
        String limpo = nome == null ? "" : nome.strip();
        if (limpo.isEmpty() || limpo.length() > MAXIMO_NOME) {
            throw new DadoInvalidoException("O nome deve ter de 1 a " + MAXIMO_NOME + " caracteres.");
        }
        return limpo;
    }

    /** Nota opcional: texto vazio vira nulo. */
    public static String nota(String nota) {
        String limpa = nota == null ? "" : nota.strip();
        if (limpa.length() > MAXIMO_NOTA) {
            throw new DadoInvalidoException("A nota deve ter no máximo " + MAXIMO_NOTA + " caracteres.");
        }
        return limpa.isEmpty() ? null : limpa;
    }
}
