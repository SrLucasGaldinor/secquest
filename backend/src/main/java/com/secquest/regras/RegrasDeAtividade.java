package com.secquest.regras;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Validação na criação e na edição de atividades. */
public final class RegrasDeAtividade {

    public static final int MAXIMO_TOTAL = 100_000;
    private static final BigDecimal MAXIMO_HORAS = BigDecimal.valueOf(10_000);

    public record Nova(Categoria categoria, String nome, Unidade unidade, Integer total,
            Integer estimativaMinutos) {
    }

    private RegrasDeAtividade() {
    }

    public static Nova nova(Categoria categoria, String nome, Unidade unidade, Integer total,
            BigDecimal estimativaHoras) {
        if (categoria == null) {
            throw new DadoInvalidoException("Informe a categoria: ESTUDO, LEITURA ou PROJETO.");
        }
        String nomeLimpo = Textos.nome(nome);
        if (categoria != Categoria.PROJETO && estimativaHoras != null) {
            throw new DadoInvalidoException("A estimativa em horas vale somente para projeto.");
        }
        return switch (categoria) {
            case ESTUDO -> {
                if (unidade != Unidade.SALAS && unidade != Unidade.AULAS) {
                    throw new DadoInvalidoException("Estudo exige a unidade SALAS ou AULAS.");
                }
                yield new Nova(categoria, nomeLimpo, unidade, total(total), null);
            }
            case LEITURA -> {
                if (unidade != null && unidade != Unidade.PAGINAS) {
                    throw new DadoInvalidoException("Leitura é sempre em páginas.");
                }
                yield new Nova(categoria, nomeLimpo, Unidade.PAGINAS, total(total), null);
            }
            case PROJETO -> {
                if (unidade != null || total != null) {
                    throw new DadoInvalidoException("Projeto não tem unidade nem total.");
                }
                yield new Nova(categoria, nomeLimpo, null, null, minutosEstimados(estimativaHoras));
            }
        };
    }

    /** Valida o total de uma edição. O total nunca fica menor que o que já foi feito. */
    public static int novoTotal(Categoria categoria, Integer total, int feito) {
        if (categoria == Categoria.PROJETO) {
            throw new DadoInvalidoException("Projeto não tem total.");
        }
        int valido = total(total);
        if (valido < feito) {
            throw new DadoInvalidoException("O total não pode ser menor que o já feito (" + feito + ").");
        }
        return valido;
    }

    private static int total(Integer total) {
        if (total == null || total < 1 || total > MAXIMO_TOTAL) {
            throw new DadoInvalidoException("O total deve ser de 1 a " + MAXIMO_TOTAL + ".");
        }
        return total;
    }

    /** Concluir e reabrir à mão vale somente para Projeto: Estudo e Leitura concluem ao chegar no total. */
    public static void validarConclusaoManual(Categoria categoria) {
        if (categoria != Categoria.PROJETO) {
            throw new DadoInvalidoException("Somente projeto pode ser concluído ou reaberto manualmente.");
        }
    }

    /** Projeto exige o tempo estimado (maior que 0 e até 10000 horas). */
    private static Integer minutosEstimados(BigDecimal horas) {
        if (horas == null) {
            throw new DadoInvalidoException("Informe o tempo estimado do projeto, em horas.");
        }
        if (horas.signum() <= 0 || horas.compareTo(MAXIMO_HORAS) > 0) {
            throw new DadoInvalidoException("A estimativa deve ser maior que 0 e no máximo 10000 horas.");
        }
        int minutos = horas.multiply(BigDecimal.valueOf(60)).setScale(0, RoundingMode.HALF_UP).intValueExact();
        return Math.max(1, minutos);
    }
}
