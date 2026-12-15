package com.secquest.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import com.secquest.registro.Registro;
import com.secquest.registro.RegistroRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

class TransacaoDoRegistroTest extends ApiTest {

    @MockitoSpyBean
    private RegistroRepository registros;

    @Test
    void falhaAoGravarDesfazOProgresso() throws Exception {
        int estudo = criarEstudo(5);
        doThrow(new IllegalStateException("falha provocada")).when(registros).save(any(Registro.class));

        erro(registrar(estudo, 30, ",\"unidadesConcluidas\":5"), 500);

        assertEquals(0, jdbc.queryForObject("SELECT feito FROM atividade", Integer.class));
        assertEquals(false, jdbc.queryForObject("SELECT concluida FROM atividade", Boolean.class));
        assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM registro", Integer.class));
    }
}
