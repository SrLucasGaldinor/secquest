package com.secquest.api;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;

class RegistroApiTest extends ApiTest {

    @Test
    void registraConcluiEDepoisRecusa() throws Exception {
        int estudo = criarEstudo(2);
        int leitura = criarLeitura(100);
        int projeto = criarProjeto();

        registrar(estudo, 10, ",\"unidadesConcluidas\":2").andExpect(jsonPath("$.unidades").value(2));
        registrar(leitura, 10, ",\"paginaAtual\":100").andExpect(jsonPath("$.paginas").value(100));
        registrar(projeto, 10, ",\"concluirAtividade\":true,\"nota\":\"  fim \"")
                .andExpect(jsonPath("$.nota").value("fim"));

        buscar("/api/atividades?concluida=true").andExpect(jsonPath("$.length()").value(3));
        erro(registrar(estudo, 10, ""), 409);
        erro(registrar(leitura, 10, ""), 409);
        erro(registrar(projeto, 10, ""), 409);
    }

    @Test
    void validacaoNoRegistro() throws Exception {
        int estudo = criarEstudo(5);
        int leitura = criarLeitura(100);
        registrar(leitura, 10, ",\"paginaAtual\":40").andExpect(status().isCreated());

        erro(registrar(estudo, 0, ""), 400);
        erro(registrar(estudo, 601, ""), 400);
        erro(registrar(estudo, 10, ",\"unidadesConcluidas\":6"), 400);
        erro(registrar(leitura, 10, ",\"paginaAtual\":39"), 400);
        erro(registrar(leitura, 10, ",\"paginaAtual\":101"), 400);
        erro(registrar(estudo, 10, ",\"nota\":\"" + "a".repeat(201) + "\""), 400);
        erro(registrar(999, 10, ""), 404);
        erro(enviar("/api/registros", "{\"atividadeId\":" + estudo + ",\"minutos\":1.5}"), 400);
        erro(registrar(estudo, 10, ",\"data\":\"2020-01-01\""), 400);
        buscar("/api/registros?mes=2026-12").andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void editaSomenteMinutosENota() throws Exception {
        int estudo = criarEstudo(5);
        String corpo = registrar(estudo, 30, ",\"unidadesConcluidas\":1,\"nota\":\"antes\"")
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(corpo, "$.id");

        editar("/api/registros/" + id, "{\"minutos\":45}")
                .andExpect(jsonPath("$.minutos").value(45))
                .andExpect(jsonPath("$.nota").value("antes"))
                .andExpect(jsonPath("$.unidades").value(1))
                .andExpect(jsonPath("$.data").value("2026-12-16"));
        editar("/api/registros/" + id, "{\"nota\":\"\"}").andExpect(jsonPath("$.nota").doesNotExist());
        erro(editar("/api/registros/" + id, "{\"minutos\":0}"), 400);
        erro(editar("/api/registros/" + id, "{\"data\":\"2020-01-01\"}"), 400);
        erro(editar("/api/registros/999", "{\"minutos\":5}"), 404);
        buscar("/api/resumo").andExpect(jsonPath("$.xpTotal").value(45));
    }

    @Test
    void listaPorMesEPorDiaMaisRecentesPrimeiroComAViradaEmSaoPaulo() throws Exception {
        int estudo = criarEstudo(50);
        agoraE("2026-12-15T02:30:00Z"); // 14/12 às 23:30
        registrar(estudo, 10, "").andExpect(jsonPath("$.data").value("2026-12-14"));
        agoraE("2026-12-15T03:00:00Z"); // 15/12 à 00:00
        registrar(estudo, 20, "").andExpect(jsonPath("$.data").value("2026-12-15"));

        buscar("/api/registros?mes=2026-12")
                .andExpect(jsonPath("$[0].minutos").value(20))
                .andExpect(jsonPath("$[0].atividadeNome").value("Curso"))
                .andExpect(jsonPath("$[1].categoria").value("ESTUDO"));
        buscar("/api/registros?dia=2026-12-14").andExpect(jsonPath("$.length()").value(1));
        buscar("/api/registros?mes=2026-11").andExpect(jsonPath("$.length()").value(0));
        erro(buscar("/api/registros"), 400);
        erro(buscar("/api/registros?mes=2026-13"), 400);
        erro(buscar("/api/registros?mes=2026-12&dia=2026-12-14"), 400);
    }
}
