package com.secquest.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class ResumoApiTest extends ApiTest {

    @Test
    void resumoVazio() throws Exception {
        buscar("/api/resumo")
                .andExpect(jsonPath("$.hoje").value("2026-12-16"))
                .andExpect(jsonPath("$.nivel").value(1))
                .andExpect(jsonPath("$.xpDoNivel").value(720))
                .andExpect(jsonPath("$.rank.indice").value(0))
                .andExpect(jsonPath("$.rank.titulo").value("NOOB"))
                .andExpect(jsonPath("$.ofensiva.atual").value(0))
                .andExpect(jsonPath("$.ofensiva.bloqueioDisponivel").value(true))
                .andExpect(jsonPath("$.ofensiva.podeUsarBloqueio").value(false));
        buscar("/api/titulos").andExpect(jsonPath("$.length()").value(20));
        erro(enviar("/api/descansos", ""), 409);
    }

    @Test
    void xpOfensivaEBloqueio() throws Exception {
        int estudo = criarEstudo(50);
        agoraE("2026-12-15T15:00:00Z");
        registrar(estudo, 600, "").andExpect(status().isCreated());
        registrar(estudo, 130, "").andExpect(status().isCreated());
        agoraE("2026-12-16T15:00:00Z");

        buscar("/api/resumo")
                .andExpect(jsonPath("$.xpTotal").value(730))
                .andExpect(jsonPath("$.nivel").value(2))
                .andExpect(jsonPath("$.xpNoNivel").value(10))
                .andExpect(jsonPath("$.ofensiva.atual").value(1))
                .andExpect(jsonPath("$.ofensiva.podeUsarBloqueio").value(true));

        enviar("/api/descansos", "").andExpect(status().isCreated())
                .andExpect(jsonPath("$.data").value("2026-12-16"));
        erro(enviar("/api/descansos", ""), 409);

        buscar("/api/resumo")
                .andExpect(jsonPath("$.ofensiva.atual").value(1))
                .andExpect(jsonPath("$.ofensiva.descansoHoje").value(true))
                .andExpect(jsonPath("$.ofensiva.bloqueioDisponivel").value(false))
                .andExpect(jsonPath("$.ofensiva.podeUsarBloqueio").value(false));
        buscar("/api/descansos?mes=2026-12").andExpect(jsonPath("$[0]").value("2026-12-16"));
        erro(buscar("/api/descansos"), 400);
    }
}
