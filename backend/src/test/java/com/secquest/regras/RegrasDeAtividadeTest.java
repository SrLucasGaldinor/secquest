package com.secquest.regras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class RegrasDeAtividadeTest {

    private static RegrasDeAtividade.Nova projeto(String horas) {
        return RegrasDeAtividade.nova(Categoria.PROJETO, "Lab", null, null,
                horas == null ? null : new BigDecimal(horas));
    }

    @Test
    void nomeSemEspacosNasPontasEComAte100() {
        assertEquals("Curso", Textos.nome("  Curso  "));
        assertThrows(DadoInvalidoException.class, () -> Textos.nome("   "));
        assertThrows(DadoInvalidoException.class, () -> Textos.nome("a".repeat(101)));
    }

    @Test
    void notaOpcionalComAte200() {
        assertNull(Textos.nota("  "));
        assertThrows(DadoInvalidoException.class, () -> Textos.nota("a".repeat(201)));
    }

    @Test
    void estudoExigeUnidadeETotal() {
        assertThrows(DadoInvalidoException.class,
                () -> RegrasDeAtividade.nova(Categoria.ESTUDO, "x", null, 10, null));
        assertThrows(DadoInvalidoException.class,
                () -> RegrasDeAtividade.nova(Categoria.ESTUDO, "x", Unidade.SALAS, 0, null));
        assertThrows(DadoInvalidoException.class,
                () -> RegrasDeAtividade.nova(Categoria.ESTUDO, "x", Unidade.SALAS, 100_001, null));
    }

    @Test
    void leituraGuardaPaginas() {
        assertEquals(Unidade.PAGINAS,
                RegrasDeAtividade.nova(Categoria.LEITURA, "Livro", null, 300, null).unidade());
    }

    @Test
    void estimativaDeProjetoViraMinutos() {
        assertThrows(DadoInvalidoException.class, () -> projeto(null)); // projeto exige a estimativa
        assertEquals(90, projeto("1.5").estimativaMinutos());
        assertEquals(1, projeto("0.001").estimativaMinutos());
        assertThrows(DadoInvalidoException.class, () -> projeto("0"));
        assertThrows(DadoInvalidoException.class, () -> projeto("10000.5"));
    }

    @Test
    void novoTotalNuncaMenorQueFeito() {
        assertEquals(5, RegrasDeAtividade.novoTotal(Categoria.ESTUDO, 5, 5));
        assertThrows(DadoInvalidoException.class,
                () -> RegrasDeAtividade.novoTotal(Categoria.ESTUDO, 4, 5));
        assertThrows(DadoInvalidoException.class,
                () -> RegrasDeAtividade.novoTotal(Categoria.PROJETO, 4, 0));
    }

    @Test
    void concluirEReabrirAMaoValeSoParaProjeto() {
        RegrasDeAtividade.validarConclusaoManual(Categoria.PROJETO);
        assertThrows(DadoInvalidoException.class, () -> RegrasDeAtividade.validarConclusaoManual(Categoria.ESTUDO));
        assertThrows(DadoInvalidoException.class, () -> RegrasDeAtividade.validarConclusaoManual(Categoria.LEITURA));
    }
}