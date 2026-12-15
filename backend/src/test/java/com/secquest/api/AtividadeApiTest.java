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
}
