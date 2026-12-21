package com.secquest.api;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Base dos testes de API: aplicação inteira sobre H2, com relógio controlado. */
@SpringBootTest
@AutoConfigureMockMvc
abstract class ApiTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @TestBean
    protected java.time.Clock clock;

    static java.time.Clock clock() {
        return new RelogioAjustavel();
    }

    @BeforeEach
    void limparBanco() throws Exception {
        // Trava de segurança: estes testes apagam tabelas e só podem rodar no banco em memória.
        try (var conexao = jdbc.getDataSource().getConnection()) {
            assertTrue(conexao.getMetaData().getURL().startsWith("jdbc:h2:mem:"));
        }
        for (String tabela : new String[] {"compra_bonus", "badge_comprado", "conquista", "dia_perfeito"}) {
            jdbc.update("DELETE FROM " + tabela);
        }
        jdbc.update("DELETE FROM registro");
        jdbc.update("DELETE FROM atividade");
        jdbc.update("DELETE FROM descanso");
        agoraE("2026-12-16T15:00:00Z"); // quarta-feira, 12:00 em São Paulo
    }

    protected void agoraE(String instanteUtc) {
        ((RelogioAjustavel) clock).ajustar(instanteUtc);
    }

    protected ResultActions enviar(String rota, String json) throws Exception {
        return mockMvc.perform(post(rota).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    protected ResultActions editar(String rota, String json) throws Exception {
        return mockMvc.perform(patch(rota).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    protected ResultActions buscar(String rota) throws Exception {
        return mockMvc.perform(get(rota));
    }

    protected static void erro(ResultActions resposta, int codigo) throws Exception {
        resposta.andExpect(status().is(codigo)).andExpect(jsonPath("$.erro").isNotEmpty());
    }

    protected int criar(String json) throws Exception {
        String corpo = enviar("/api/atividades", json).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(corpo, "$.id");
    }

    protected int criarEstudo(int total) throws Exception {
        return criar("{\"categoria\":\"ESTUDO\",\"nome\":\"Curso\",\"unidade\":\"AULAS\",\"total\":" + total + "}");
    }

    protected int criarLeitura(int total) throws Exception {
        return criar("{\"categoria\":\"LEITURA\",\"nome\":\"Livro\",\"total\":" + total + "}");
    }

    protected int criarProjeto() throws Exception {
        return criar("{\"categoria\":\"PROJETO\",\"nome\":\"Lab DHCP\",\"estimativaHoras\":2}");
    }

    protected ResultActions registrar(int atividade, int minutos, String extras) throws Exception {
        return enviar("/api/registros",
                "{\"atividadeId\":" + atividade + ",\"minutos\":" + minutos + extras + "}");
    }
}
