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

    @Test
    void semanaTotaisFimDoDiaEXpPorMinuto() throws Exception {
        int estudo = criarEstudo(50);
        int leitura = criarLeitura(500);
        int projeto = criarProjeto();
        agoraE("2026-12-13T15:00:00Z"); // domingo da semana anterior
        registrar(estudo, 100, "").andExpect(status().isCreated());
        agoraE("2026-12-14T15:00:00Z"); // segunda
        registrar(estudo, 60, "").andExpect(status().isCreated());
        agoraE("2026-12-15T15:00:00Z"); // terça: bloqueio semanal
        enviar("/api/descansos", "").andExpect(status().isCreated());
        agoraE("2026-12-16T15:00:00Z"); // quarta, 12:00 em São Paulo
        registrar(leitura, 30, ",\"paginaAtual\":10").andExpect(status().isCreated());
        registrar(projeto, 15, "").andExpect(status().isCreated());

        buscar("/api/resumo")
                .andExpect(jsonPath("$.xpPorMinuto").value(1))
                .andExpect(jsonPath("$.minutosHoje").value(45))
                .andExpect(jsonPath("$.xpTotal").value(205))
                .andExpect(jsonPath("$.semana.dias.length()").value(7))
                .andExpect(jsonPath("$.semana.dias[0].data").value("2026-12-14"))
                .andExpect(jsonPath("$.semana.dias[0].registrou").value(true))
                .andExpect(jsonPath("$.semana.dias[1].registrou").value(false))
                .andExpect(jsonPath("$.semana.dias[1].descanso").value(true))
                .andExpect(jsonPath("$.semana.dias[2].registrou").value(true))
                .andExpect(jsonPath("$.semana.dias[3].descanso").value(false))
                .andExpect(jsonPath("$.semana.dias[6].data").value("2026-12-20"))
                .andExpect(jsonPath("$.semana.minutos").value(105))
                .andExpect(jsonPath("$.totais.minutosTotal").value(205))
                .andExpect(jsonPath("$.totais.minutosEstudo").value(160))
                .andExpect(jsonPath("$.totais.minutosLeitura").value(30))
                .andExpect(jsonPath("$.totais.minutosProjeto").value(15))
                .andExpect(jsonPath("$.totais.diasComRegistro").value(3))
                .andExpect(jsonPath("$.totais.primeiroDia").value("2026-12-13"));
    }

    @Test
    void totaisVaziosEPrimeiroDiaPodeSerUmDescanso() throws Exception {
        buscar("/api/resumo")
                .andExpect(jsonPath("$.totais.minutosTotal").value(0))
                .andExpect(jsonPath("$.totais.minutosProjeto").value(0))
                .andExpect(jsonPath("$.totais.diasComRegistro").value(0))
                .andExpect(jsonPath("$.totais.primeiroDia").doesNotExist())
                .andExpect(jsonPath("$.semana.minutos").value(0))
                .andExpect(jsonPath("$.semana.dias[0].registrou").value(false));
    }

    @Test
    void fimDoDiaEhAMeiaNoiteDeSaoPauloEVira() throws Exception {
        agoraE("2026-12-17T02:30:00Z"); // 23:30 de 16/12 em São Paulo
        buscar("/api/resumo")
                .andExpect(jsonPath("$.hoje").value("2026-12-16"))
                .andExpect(jsonPath("$.fimDoDia").value("2026-12-17T03:00:00Z"));
        agoraE("2026-12-17T03:00:00Z"); // 00:00 de 17/12
        buscar("/api/resumo")
                .andExpect(jsonPath("$.hoje").value("2026-12-17"))
                .andExpect(jsonPath("$.fimDoDia").value("2026-12-18T03:00:00Z"));
    }
}