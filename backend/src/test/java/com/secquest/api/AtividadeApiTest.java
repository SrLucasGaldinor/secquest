package com.secquest.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import org.junit.jupiter.api.Test;

class AtividadeApiTest extends ApiTest {

    @Test
    void criaListaEFiltra() throws Exception {
        int estudo = criarEstudo(10);
        criarLeitura(200);
        criarProjeto();
        registrar(estudo, 25, "").andExpect(status().isCreated());

        buscar("/api/atividades").andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].minutosRegistrados").value(25))
                .andExpect(jsonPath("$[1].unidade").value("PAGINAS"))
                .andExpect(jsonPath("$[2].estimativaMinutos").value(120));
        buscar("/api/atividades?categoria=LEITURA").andExpect(jsonPath("$.length()").value(1));
        buscar("/api/atividades?concluida=true").andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void validacaoNaCriacao() throws Exception {
        erro(enviar("/api/atividades", "{}"), 400);
        erro(enviar("/api/atividades", "{\"categoria\":\"OUTRA\",\"nome\":\"x\"}"), 400);
        erro(enviar("/api/atividades", "{\"categoria\":\"ESTUDO\",\"nome\":\" \",\"unidade\":\"SALAS\",\"total\":1}"), 400);
        erro(enviar("/api/atividades", "isto não é json"), 400);
        erro(buscar("/api/atividades?categoria=OUTRA"), 400);
    }

    @Test
    void editarTotalRecalculaAConclusao() throws Exception {
        int id = criarEstudo(10);
        registrar(id, 30, ",\"unidadesConcluidas\":4").andExpect(status().isCreated());

        erro(editar("/api/atividades/" + id, "{\"total\":3}"), 400);
        editar("/api/atividades/" + id, "{\"total\":4}")
                .andExpect(jsonPath("$.concluida").value(true))
                .andExpect(jsonPath("$.concluidaEm").isNotEmpty())
                .andExpect(jsonPath("$.minutosRegistrados").value(30));
        editar("/api/atividades/" + id, "{\"nome\":\"  Novo nome \"}")
                .andExpect(jsonPath("$.nome").value("Novo nome"))
                .andExpect(jsonPath("$.concluida").value(true));
        editar("/api/atividades/" + id, "{\"total\":8}")
                .andExpect(jsonPath("$.concluida").value(false))
                .andExpect(jsonPath("$.concluidaEm").doesNotExist());
    }

    @Test
    void naoEncontradoENaoHaDelete() throws Exception {
        erro(editar("/api/atividades/999", "{\"nome\":\"x\"}"), 404);
        erro(buscar("/api/nao-existe"), 404);
        int id = criarProjeto();
        erro(editar("/api/atividades/" + id, "{\"total\":5}"), 400);
        erro(mockMvc.perform(delete("/api/atividades/" + id)), 405);
    }

    @Test
    void listaTrazSessoesEUltimaSessao() throws Exception {
        int estudo = criarEstudo(10);
        criarLeitura(200);
        agoraE("2026-12-15T15:00:00Z");
        registrar(estudo, 20, ",\"unidadesConcluidas\":1").andExpect(status().isCreated());
        agoraE("2026-12-16T15:00:00Z");
        registrar(estudo, 30, ",\"unidadesConcluidas\":2").andExpect(status().isCreated());

        buscar("/api/atividades")
                .andExpect(jsonPath("$[0].sessoes").value(2))
                .andExpect(jsonPath("$[0].ultimaSessao").value("2026-12-16"))
                .andExpect(jsonPath("$[0].minutosRegistrados").value(50))
                .andExpect(jsonPath("$[1].sessoes").value(0))
                .andExpect(jsonPath("$[1].ultimaSessao").doesNotExist());
    }

    @Test
    void detalheTrazAsSeisSessoesMaisRecentes() throws Exception {
        int id = criarEstudo(100);
        for (int dia = 1; dia <= 7; dia++) {
            agoraE("2026-12-0" + dia + "T15:00:00Z");
            registrar(id, 10 + dia, ",\"unidadesConcluidas\":1").andExpect(status().isCreated());
        }
        agoraE("2026-12-07T18:00:00Z");
        registrar(id, 99, "").andExpect(status().isCreated()); // mesmo dia, lançada por último

        buscar("/api/atividades/" + id)
                .andExpect(jsonPath("$.atividade.sessoes").value(8))
                .andExpect(jsonPath("$.atividade.minutosRegistrados").value(11 + 12 + 13 + 14 + 15 + 16 + 17 + 99))
                .andExpect(jsonPath("$.sessoesRecentes.length()").value(6))
                .andExpect(jsonPath("$.sessoesRecentes[0].minutos").value(99))
                .andExpect(jsonPath("$.sessoesRecentes[1].minutos").value(17))
                .andExpect(jsonPath("$.sessoesRecentes[1].unidades").value(1))
                .andExpect(jsonPath("$.sessoesRecentes[5].data").value("2026-12-03"));
        erro(buscar("/api/atividades/999"), 404);
    }

    @Test
    void projetoConcluiEReabreSoPeloPatch() throws Exception {
        int projeto = criarProjeto();
        registrar(projeto, 30, "").andExpect(status().isCreated());
        buscar("/api/atividades/" + projeto).andExpect(jsonPath("$.atividade.concluida").value(false));

        editar("/api/atividades/" + projeto, "{\"concluida\":true}")
                .andExpect(jsonPath("$.concluida").value(true))
                .andExpect(jsonPath("$.concluidaEm").isNotEmpty())
                .andExpect(jsonPath("$.minutosRegistrados").value(30));
        erro(registrar(projeto, 10, ""), 409);

        editar("/api/atividades/" + projeto, "{\"concluida\":false}")
                .andExpect(jsonPath("$.concluida").value(false))
                .andExpect(jsonPath("$.concluidaEm").doesNotExist());
        registrar(projeto, 10, "").andExpect(status().isCreated());

        // Estudo e Leitura concluem sozinhos ao chegar no total; não há concluir manual.
        erro(editar("/api/atividades/" + criarEstudo(5), "{\"concluida\":true}"), 400);
        erro(editar("/api/atividades/" + criarLeitura(50), "{\"concluida\":false}"), 400);
    }

    @Test
    void projetoExigeEstimativaDeAte10000Horas() throws Exception {
        erro(enviar("/api/atividades", "{\"categoria\":\"PROJETO\",\"nome\":\"Sem tempo\"}"), 400);
        erro(enviar("/api/atividades", "{\"categoria\":\"PROJETO\",\"nome\":\"Zero\",\"estimativaHoras\":0}"), 400);
        erro(enviar("/api/atividades", "{\"categoria\":\"PROJETO\",\"nome\":\"Muito\",\"estimativaHoras\":10001}"), 400);
        enviar("/api/atividades", "{\"categoria\":\"PROJETO\",\"nome\":\"No limite\",\"estimativaHoras\":10000}")
                .andExpect(status().isCreated());
        enviar("/api/atividades", "{\"categoria\":\"PROJETO\",\"nome\":\"Meia hora\",\"estimativaHoras\":0.5}")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.estimativaMinutos").value(30));
    }

    @Test
    void nomeRepetidoEmAndamentoNaMesmaCategoriaEh409() throws Exception {
        criarEstudo(5); // "Curso"
        erro(enviar("/api/atividades",
                "{\"categoria\":\"ESTUDO\",\"nome\":\"  cURSO \",\"unidade\":\"AULAS\",\"total\":3}"), 409);
        // Outra categoria pode ter o mesmo nome.
        criar("{\"categoria\":\"LEITURA\",\"nome\":\"CURSO\",\"total\":10}");

        // Atividade concluída libera o nome.
        int pequena = criar("{\"categoria\":\"ESTUDO\",\"nome\":\"Rapida\",\"unidade\":\"SALAS\",\"total\":1}");
        registrar(pequena, 5, ",\"unidadesConcluidas\":1").andExpect(status().isCreated());
        criar("{\"categoria\":\"ESTUDO\",\"nome\":\"rapida\",\"unidade\":\"SALAS\",\"total\":2}");
        buscar("/api/atividades").andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void renomearOuReabrirParaNomeOcupadoEh409() throws Exception {
        criarEstudo(5); // "Curso"
        int outro = criar("{\"categoria\":\"ESTUDO\",\"nome\":\"Outro\",\"unidade\":\"AULAS\",\"total\":5}");
        erro(editar("/api/atividades/" + outro, "{\"nome\":\"CURSO\"}"), 409);
        editar("/api/atividades/" + outro, "{\"nome\":\"outro\"}").andExpect(jsonPath("$.nome").value("outro"));

        int projeto = criarProjeto(); // "Lab DHCP"
        editar("/api/atividades/" + projeto, "{\"concluida\":true}").andExpect(status().isOk());
        criarProjeto(); // o nome estava livre
        erro(editar("/api/atividades/" + projeto, "{\"concluida\":false}"), 409);
    }
}