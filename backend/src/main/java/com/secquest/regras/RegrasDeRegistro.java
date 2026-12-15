package com.secquest.regras;

/** O que uma sessão de estudo faz com a atividade. */
public final class RegrasDeRegistro {

    public static final int MINIMO_MINUTOS = 1;
    public static final int MAXIMO_MINUTOS = 600;

    /** Estado da atividade antes da sessão. */
    public record Situacao(Categoria categoria, Integer total, int feito, boolean concluida) {
    }

    /** Progresso informado na sessão. Cada categoria aceita somente o seu campo. */
    public record Informado(Integer unidadesConcluidas, Integer paginaAtual, Boolean concluirAtividade) {
    }

    /** Novo estado da atividade e o que a sessão somou. */
    public record Resultado(int feito, boolean concluida, int paginas, int unidades) {
    }

    private RegrasDeRegistro() {
    }

    public static int minutos(Integer minutos) {
        if (minutos == null || minutos < MINIMO_MINUTOS || minutos > MAXIMO_MINUTOS) {
            throw new DadoInvalidoException(
                    "Os minutos devem ser de " + MINIMO_MINUTOS + " a " + MAXIMO_MINUTOS + ".");
        }
        return minutos;
    }

    public static Resultado aplicar(Situacao atividade, Informado informado) {
        if (atividade.concluida()) {
            throw new ConflitoRegraException("Atividade concluída não aceita registro.");
        }
        return switch (atividade.categoria()) {
            case ESTUDO -> estudo(atividade, informado);
            case LEITURA -> leitura(atividade, informado);
            case PROJETO -> projeto(atividade, informado);
        };
    }

    private static Resultado estudo(Situacao atividade, Informado informado) {
        recusar(informado.paginaAtual(), "A página atual vale somente para leitura.");
        recusar(informado.concluirAtividade(), "Concluir pela caixa vale somente para projeto.");

        int restante = atividade.total() - atividade.feito();
        int unidades = informado.unidadesConcluidas() == null ? 0 : informado.unidadesConcluidas();
        if (unidades < 0 || unidades > restante) {
            throw new DadoInvalidoException("As unidades concluídas devem ser de 0 a " + restante + ".");
        }
        int feito = atividade.feito() + unidades;
        return new Resultado(feito, feito == atividade.total(), 0, unidades);
    }

    private static Resultado leitura(Situacao atividade, Informado informado) {
        recusar(informado.unidadesConcluidas(), "Unidades concluídas valem somente para estudo.");
        recusar(informado.concluirAtividade(), "Concluir pela caixa vale somente para projeto.");

        int pagina = informado.paginaAtual() == null ? atividade.feito() : informado.paginaAtual();
        if (pagina < atividade.feito() || pagina > atividade.total()) {
            throw new DadoInvalidoException(
                    "A página atual deve ser de " + atividade.feito() + " a " + atividade.total() + ".");
        }
        return new Resultado(pagina, pagina == atividade.total(), pagina - atividade.feito(), 0);
    }

    private static Resultado projeto(Situacao atividade, Informado informado) {
        recusar(informado.unidadesConcluidas(), "Unidades concluídas valem somente para estudo.");
        recusar(informado.paginaAtual(), "A página atual vale somente para leitura.");

        boolean concluir = Boolean.TRUE.equals(informado.concluirAtividade());
        return new Resultado(atividade.feito(), concluir, 0, 0);
    }

    private static void recusar(Object campo, String mensagem) {
        if (campo != null) {
            throw new DadoInvalidoException(mensagem);
        }
    }
}
