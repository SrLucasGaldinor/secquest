package com.secquest.regras;

import java.time.LocalDate;

/**
 * Missões do dia, sorteadas pela data: o mesmo dia sempre gera as mesmas. Porte função por função do protótipo
 * (hashSeed, mulberry32 e missionsFor). O MissoesTest confere 1461 dias gerados pelo código original.
 */
public final class Missoes {

    public enum Tipo {
        MINUTOS, PAGINAS
    }

    public record Meta(Tipo tipo, int meta) {
    }

    public record DoDia(Meta estudo, Meta leitura, Meta projeto, double dificuldade, int circuitos) {
        public Meta meta(Categoria categoria) {
            return switch (categoria) {
                case ESTUDO -> estudo;
                case LEITURA -> leitura;
                case PROJETO -> projeto;
            };
        }
    }

    private static final int MIN_MINUTOS = 10;
    private static final int MAX_MINUTOS = 60;
    private static final int MIN_PAGINAS = 5;
    private static final int MAX_PAGINAS = 15;
    private static final int PASSO_MINUTOS = 5;
    private static final double MEDIA_MINIMA = 0.12;
    private static final double MEDIA_MAXIMA = 0.65;
    private static final double AMPLITUDE_MAXIMA = 0.7;

    private Missoes() {
    }

    public static DoDia doDia(LocalDate data) {
        Sorteio r = new Sorteio(semente("secquest:" + data));
        double[] x = {0.4, 0.4, 0.4};
        for (int tentativa = 0; tentativa < 300; tentativa++) {
            double[] c = {r.proximo(), r.proximo(), r.proximo()};
            double media = (c[0] + c[1] + c[2]) / 3;
            double amplitude = Math.max(c[0], Math.max(c[1], c[2])) - Math.min(c[0], Math.min(c[1], c[2]));
            if (media >= MEDIA_MINIMA && media <= MEDIA_MAXIMA && amplitude <= AMPLITUDE_MAXIMA) {
                x = c;
                break;
            }
        }
        // O tipo da leitura continua o mesmo fluxo aleatório.
        boolean porPaginas = r.proximo() < 0.5;
        Meta leitura = porPaginas
                ? new Meta(Tipo.PAGINAS, limitar(Math.round(MIN_PAGINAS + (MAX_PAGINAS - MIN_PAGINAS) * x[1]),
                        MIN_PAGINAS, MAX_PAGINAS))
                : minutos(x[1]);
        Meta estudo = minutos(x[0]);
        Meta projeto = minutos(x[2]);
        // Dificuldade real do dia, calculada sobre as metas já arredondadas.
        double xLeitura = porPaginas
                ? (leitura.meta() - MIN_PAGINAS) / (double) (MAX_PAGINAS - MIN_PAGINAS)
                : normalizar(leitura.meta());
        double dificuldade = (normalizar(estudo.meta()) + xLeitura + normalizar(projeto.meta())) / 3;
        double t = Math.max(0, Math.min(1, (dificuldade - MEDIA_MINIMA) / (MEDIA_MAXIMA - MEDIA_MINIMA)));
        int circuitos = (int) Math.round(
                Catalogo.CIRCUITOS_MINIMO + (Catalogo.CIRCUITOS_MAXIMO - Catalogo.CIRCUITOS_MINIMO) * t);
        return new DoDia(estudo, leitura, projeto, dificuldade, circuitos);
    }

    private static double normalizar(int minutos) {
        return (minutos - MIN_MINUTOS) / (double) (MAX_MINUTOS - MIN_MINUTOS);
    }

    private static Meta minutos(double v) {
        double bruto = MIN_MINUTOS + (MAX_MINUTOS - MIN_MINUTOS) * v;
        return new Meta(Tipo.MINUTOS,
                limitar(Math.round(bruto / PASSO_MINUTOS) * PASSO_MINUTOS, MIN_MINUTOS, MAX_MINUTOS));
    }

    private static int limitar(long valor, int minimo, int maximo) {
        return (int) Math.max(minimo, Math.min(maximo, valor));
    }

    /** FNV-1a de 32 bits. A multiplicação de int do Java descarta os bits altos, como o Math.imul. */
    static int semente(String texto) {
        int h = (int) 2166136261L;
        for (int i = 0; i < texto.length(); i++) {
            h ^= texto.charAt(i);
            h *= 16777619;
        }
        return h;
    }

    /** mulberry32. */
    private static final class Sorteio {
        private int a;

        Sorteio(int semente) {
            a = semente;
        }

        double proximo() {
            a += 0x6D2B79F5;
            int t = (a ^ (a >>> 15)) * (1 | a);
            t = (t + (t ^ (t >>> 7)) * (61 | t)) ^ t;
            return Integer.toUnsignedLong(t ^ (t >>> 14)) / 4294967296.0;
        }
    }
}
