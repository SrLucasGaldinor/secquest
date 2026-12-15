package com.secquest.regras;

import java.util.List;

/** Títulos por nível. Ainda não são definitivos: troque somente aqui. */
public final class Titulos {

    public static final List<String> TODOS = List.of(
            "NOOB", "Script Kid", "Estagiário SOC", "Analista N1", "Analista N2",
            "Admin", "Pentester Jr", "Pentester", "Threat Hunter", "Bug Hunter",
            "Red Team", "Reverse Engineer", "Exploit Dev", "Zero-Day", "Elite",
            "Guru", "Ghost", "Mr. Robot", "APT", "Lenda");

    public record Rank(int indice, String titulo) {
    }

    private Titulos() {
    }

    public static Rank doNivel(int nivel) {
        int indice = Math.min(nivel, TODOS.size()) - 1;
        return new Rank(indice, TODOS.get(indice));
    }
}
