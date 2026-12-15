package com.secquest.regras;

/** XP e nível. 1 minuto registrado = 1 XP; o nível L exige 720 × (L − 1)² XP no total. */
public final class Xp {

    private static final long CURVA = 720;

    public record Progresso(long xpTotal, int nivel, long xpNoNivel, long xpDoNivel) {
    }

    private Xp() {
    }

    public static long xpParaNivel(int nivel) {
        long degraus = nivel - 1L;
        return CURVA * degraus * degraus;
    }

    public static Progresso calcular(long xpTotal) {
        int nivel = 1;
        while (xpParaNivel(nivel + 1) <= xpTotal) {
            nivel++;
        }
        long base = xpParaNivel(nivel);
        return new Progresso(xpTotal, nivel, xpTotal - base, xpParaNivel(nivel + 1) - base);
    }
}
