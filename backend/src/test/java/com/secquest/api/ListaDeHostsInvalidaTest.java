package com.secquest.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

/**
 * Lista de hosts mal escrita: as entradas inválidas são ignoradas (com aviso no log), nunca viram curinga, e o
 * app sobe do mesmo jeito. Só a entrada boa (nome falso) vale.
 */
@TestPropertySource(properties = "app.hosts-permitidos=*, https://x.exemplo.test, a/b, , com espaco.test, maquina.exemplo.test")
class ListaDeHostsInvalidaTest extends ApiTest {

    @Test
    void oAppSobeEAEntradaBoaFunciona() throws Exception {
        mockMvc.perform(get("/api/saude").header("Host", "maquina.exemplo.test:8443")).andExpect(status().isOk());
        mockMvc.perform(get("/api/saude").header("Host", "localhost:8080")).andExpect(status().isOk());
    }

    @Test
    void entradasInvalidasNaoViramPermissao() throws Exception {
        for (String host : new String[] {"qualquer.exemplo.test", "x.exemplo.test", "https", "a", "b", "espaco.test",
                "com", "*"}) {
            mockMvc.perform(get("/api/saude").header("Host", host)).andExpect(status().isForbidden());
        }
    }
}
