package com.secquest.regras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.secquest.regras.RegrasDeRegistro.Informado;
import com.secquest.regras.RegrasDeRegistro.Resultado;
import com.secquest.regras.RegrasDeRegistro.Situacao;
import org.junit.jupiter.api.Test;

class RegrasDeRegistroTest {

    private static final Situacao ESTUDO = new Situacao(Categoria.ESTUDO, 10, 7, false);
    private static final Situacao LEITURA = new Situacao(Categoria.LEITURA, 200, 50, false);
    private static final Situacao PROJETO = new Situacao(Categoria.PROJETO, null, 0, false);

    private static Informado unidades(Integer n) {
        return new Informado(n, null, null);
    }

    private static Informado pagina(Integer n) {
        return new Informado(null, n, null);
    }

    @Test
    void minutosDe1A600() {
        assertEquals(1, RegrasDeRegistro.minutos(1));
        assertEquals(600, RegrasDeRegistro.minutos(600));
        assertThrows(DadoInvalidoException.class, () -> RegrasDeRegistro.minutos(0));
        assertThrows(DadoInvalidoException.class, () -> RegrasDeRegistro.minutos(601));
        assertThrows(DadoInvalidoException.class, () -> RegrasDeRegistro.minutos(null));
    }

    @Test
    void atividadeConcluidaNaoAceitaRegistro() {
        Situacao concluida = new Situacao(Categoria.ESTUDO, 10, 10, true);
        assertThrows(ConflitoRegraException.class, () -> RegrasDeRegistro.aplicar(concluida, unidades(0)));
    }

    @Test
    void estudoSomaEConclui() {
        assertEquals(new Resultado(9, false, 0, 2), RegrasDeRegistro.aplicar(ESTUDO, unidades(2)));
        assertEquals(new Resultado(10, true, 0, 3), RegrasDeRegistro.aplicar(ESTUDO, unidades(3)));
        assertEquals(new Resultado(7, false, 0, 0), RegrasDeRegistro.aplicar(ESTUDO, unidades(null)));
    }

    @Test
    void estudoRecusaUnidadesAcimaDoRestanteOuNegativas() {
        assertThrows(DadoInvalidoException.class, () -> RegrasDeRegistro.aplicar(ESTUDO, unidades(4)));
        assertThrows(DadoInvalidoException.class, () -> RegrasDeRegistro.aplicar(ESTUDO, unidades(-1)));
    }

    @Test
    void leituraCalculaPaginasEConclui() {
        assertEquals(new Resultado(80, false, 30, 0), RegrasDeRegistro.aplicar(LEITURA, pagina(80)));
        assertEquals(new Resultado(200, true, 150, 0), RegrasDeRegistro.aplicar(LEITURA, pagina(200)));
        assertEquals(new Resultado(50, false, 0, 0), RegrasDeRegistro.aplicar(LEITURA, pagina(null)));
    }

    @Test
    void leituraRecusaPaginaMenorQueFeitoOuMaiorQueTotal() {
        assertThrows(DadoInvalidoException.class, () -> RegrasDeRegistro.aplicar(LEITURA, pagina(49)));
        assertThrows(DadoInvalidoException.class, () -> RegrasDeRegistro.aplicar(LEITURA, pagina(201)));
    }

    @Test
    void projetoConcluiSoQuandoPedido() {
        assertEquals(new Resultado(0, true, 0, 0),
                RegrasDeRegistro.aplicar(PROJETO, new Informado(null, null, true)));
        assertEquals(new Resultado(0, false, 0, 0),
                RegrasDeRegistro.aplicar(PROJETO, new Informado(null, null, null)));
    }

    @Test
    void recusaCampoDeOutraCategoria() {
        assertThrows(DadoInvalidoException.class, () -> RegrasDeRegistro.aplicar(ESTUDO, pagina(3)));
        assertThrows(DadoInvalidoException.class, () -> RegrasDeRegistro.aplicar(LEITURA, unidades(1)));
        assertThrows(DadoInvalidoException.class, () -> RegrasDeRegistro.aplicar(PROJETO, unidades(1)));
    }
}
