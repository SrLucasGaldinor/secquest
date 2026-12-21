package com.secquest.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.secquest.conquista.Retroativo;
import com.secquest.regras.Categoria;
import com.secquest.regras.Missoes;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;

/** Missões, dia perfeito, bônus, Loja e conquistas pela API, sobre H2. */
class JogoApiTest extends ApiTest {

    @Autowired
    private Retroativo retroativo;

    private static final LocalDate HOJE = LocalDate.parse("2026-12-16");

    @Test
    void sessoesFechamAsTresMissoesEODiaEPagoUmaVezSo() throws Exception {
        for (Missoes.Tipo tipo : Missoes.Tipo.values()) {
            limpar();
            LocalDate dia = diaComLeituraEm(tipo);
            agoraE(dia + "T15:00:00Z");
            Missoes.DoDia m = Missoes.doDia(dia);
            int estudo = criarEstudo(50);
            int leitura = criarLeitura(500);
            int projeto = criarProjeto();

            registrar(estudo, m.estudo().meta(), "")
                    .andExpect(jsonPath("$.missoesCumpridas[0]").value("ESTUDO"))
                    .andExpect(jsonPath("$.circuitosGanhos").value(0));
            int minutosDeLeitura = tipo == Missoes.Tipo.MINUTOS ? m.leitura().meta() : 10;
            int pagina = tipo == Missoes.Tipo.PAGINAS ? m.leitura().meta() : 0;
            registrar(leitura, minutosDeLeitura, ",\"paginaAtual\":" + pagina)
                    .andExpect(jsonPath("$.missoesCumpridas[0]").value("LEITURA"))
                    .andExpect(jsonPath("$.circuitosGanhos").value(0));

            // A prévia já avisa que esta sessão fecha o dia.
            buscar("/api/registros/previa?categoria=PROJETO&minutos=" + m.projeto().meta())
                    .andExpect(jsonPath("$.circuitos").value(m.circuitos()))
                    .andExpect(jsonPath("$.xp").value(m.projeto().meta()));
            registrar(projeto, m.projeto().meta(), "")
                    .andExpect(jsonPath("$.missoesCumpridas[0]").value("PROJETO"))
                    .andExpect(jsonPath("$.circuitosGanhos").value(m.circuitos()));

            registrar(projeto, 30, "")
                    .andExpect(jsonPath("$.missoesCumpridas.length()").value(0))
                    .andExpect(jsonPath("$.circuitosGanhos").value(0));
            buscar("/api/registros/previa?categoria=PROJETO&minutos=30").andExpect(jsonPath("$.circuitos").value(0));
            buscar("/api/resumo")
                    .andExpect(jsonPath("$.circuitos").value(m.circuitos()))
                    .andExpect(jsonPath("$.diasPerfeitos").value(1))
                    .andExpect(jsonPath("$.missoes.diaPerfeito").value(true))
                    .andExpect(jsonPath("$.missoes.itens[1].tipo").value(tipo.name()))
                    .andExpect(jsonPath("$.missoes.itens[2].cumprida").value(true));
        }
    }

    @Test
    void editarSessaoParaBaixoNaoTiraODiaPerfeito() throws Exception {
        Missoes.DoDia m = Missoes.doDia(HOJE);
        int primeira = fecharDiaPerfeito(m);
        editar("/api/registros/" + primeira, "{\"minutos\":1}").andExpect(status().isOk());
        buscar("/api/resumo")
                .andExpect(jsonPath("$.circuitos").value(m.circuitos()))
                .andExpect(jsonPath("$.missoes.diaPerfeito").value(true))
                .andExpect(jsonPath("$.missoes.itens[0].cumprida").value(false));
    }

    @Test
    void bonusEConsumidoNaOrdemEEditarNaoRecalcula() throws Exception {
        circuitos(200);
        ofensivaDe(45);
        enviar("/api/loja/bonus/x2-1/comprar", "").andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(188));
        enviar("/api/loja/bonus/x3-1/comprar", "").andExpect(jsonPath("$.saldo").value(160))
                .andExpect(jsonPath("$.fila.length()").value(2));
        int estudo = criarEstudo(50);
        buscar("/api/registros/previa?categoria=ESTUDO&minutos=90")
                .andExpect(jsonPath("$.bonus").value(120))
                .andExpect(jsonPath("$.xp").value(210));
        // 45 min: só a primeira compra, que fica com 15 min.
        int id = JsonPath.read(corpo(registrar(estudo, 45, "")), "$.id");
        buscar("/api/loja").andExpect(jsonPath("$.fila[0].restanteMinutos").value(15));
        // 45 min: acaba a primeira (15) e usa 30 do triplo.
        registrar(estudo, 45, "").andExpect(jsonPath("$.bonusXp").value(15 + 30 * 2));
        editar("/api/registros/" + id, "{\"minutos\":10}").andExpect(jsonPath("$.bonusXp").value(45));
        buscar("/api/loja").andExpect(jsonPath("$.fila.length()").value(1))
                .andExpect(jsonPath("$.fila[0].restanteMinutos").value(30));
        // XP = minutos (45 antigos + 10 editado + 45) + bônus (45 + 75).
        buscar("/api/resumo").andExpect(jsonPath("$.xpTotal").value(45 + 10 + 45 + 45 + 75));
    }

    @Test
    void lojaRecusaEDevolve404Ou409() throws Exception {
        erro(enviar("/api/loja/badges/nao-existe/comprar", ""), 404);
        erro(enviar("/api/loja/bonus/nao-existe/comprar", ""), 404);
        erro(enviar("/api/loja/badges/green/equipar", ""), 409);
        erro(enviar("/api/loja/badges/green/comprar", ""), 409); // sem saldo
        circuitos(160);
        erro(enviar("/api/loja/bonus/x2-1/comprar", ""), 409); // sem ofensiva
        enviar("/api/loja/badges/green/comprar", "")
                .andExpect(jsonPath("$.saldo").value(110))
                .andExpect(jsonPath("$.equipado.id").value("green"));
        erro(enviar("/api/loja/badges/green/comprar", ""), 409); // já comprado
        enviar("/api/loja/badges/blue/comprar", "")
                .andExpect(jsonPath("$.saldo").value(10))
                .andExpect(jsonPath("$.equipado.id").value("blue"))
                .andExpect(jsonPath("$.grupos[0].badges[0].adquirido").value(true))
                .andExpect(jsonPath("$.grupos[0].badges[0].equipado").value(false));
        enviar("/api/loja/badges/green/equipar", "").andExpect(jsonPath("$.equipado.id").value("green"));
        enviar("/api/loja/badges/green/remover", "").andExpect(jsonPath("$.equipado").doesNotExist());
        buscar("/api/resumo").andExpect(jsonPath("$.circuitos").value(10));
        buscar("/api/conquistas/novas").andExpect(jsonPath("$[0].id").value("hat1"));
    }

    @Test
    void limiteSemanalDeCompras() throws Exception {
        circuitos(500);
        ofensivaDe(15);
        for (int i = 0; i < 3; i++) {
            enviar("/api/loja/bonus/x2-1/comprar", "").andExpect(status().isOk());
        }
        erro(enviar("/api/loja/bonus/x2-1/comprar", ""), 409);
        buscar("/api/loja").andExpect(jsonPath("$.comprasNaSemana").value(3))
                .andExpect(jsonPath("$.limiteDaSemana").value(3));
        ofensivaDe(90);
        buscar("/api/loja").andExpect(jsonPath("$.limiteDaSemana").value(5));
        enviar("/api/loja/bonus/x2-1/comprar", "").andExpect(status().isOk());
    }

    @Test
    void conquistaNovaSoSaiDaListaDepoisDeAvisada() throws Exception {
        int estudo = criarEstudo(50);
        registrar(estudo, 30, "");
        buscar("/api/conquistas/novas").andExpect(jsonPath("$[0].id").value("first"));
        buscar("/api/conquistas/novas").andExpect(jsonPath("$.length()").value(1));
        enviar("/api/conquistas/avisadas", "{\"ids\":[\"first\"]}").andExpect(status().isNoContent());
        buscar("/api/conquistas/novas").andExpect(jsonPath("$.length()").value(0));
        buscar("/api/conquistas")
                .andExpect(jsonPath("$.total").value(50))
                .andExpect(jsonPath("$.desbloqueadas[0].id").value("first"))
                .andExpect(jsonPath("$.desbloqueadas[0].desbloqueadaEm").value("2026-12-16"))
                .andExpect(jsonPath("$.bloqueadas.length()").value(49));
    }

    @Test
    void concluirProjetoEUsarDescansoDesbloqueiam() throws Exception {
        int projeto = criarProjeto();
        editar("/api/atividades/" + projeto, "{\"concluida\":true}").andExpect(status().isOk());
        buscar("/api/conquistas/novas").andExpect(jsonPath("$[0].id").value("finProj1"));
        agoraE("2026-12-15T15:00:00Z");
        registrar(criarEstudo(5), 10, "");
        agoraE("2026-12-16T15:00:00Z");
        enviar("/api/descansos", "").andExpect(status().isCreated());
        buscar("/api/conquistas/novas").andExpect(jsonPath("$[?(@.id=='rest1')]").isNotEmpty());
    }

    @Test
    void passoRetroativoCreditaComADataDoDiaESoRodaUmaVez() throws Exception {
        int estudo = criarEstudo(50);
        int leitura = criarLeitura(500);
        int projeto = criarProjeto();
        LocalDate dia = LocalDate.parse("2026-12-01");
        Missoes.DoDia m = Missoes.doDia(dia);
        // Como o app antigo gravava: só os registros, sem dia perfeito nem conquistas.
        inserir(estudo, dia, m.estudo().meta(), 0);
        inserir(leitura, dia, 60, 15);
        inserir(projeto, dia, m.projeto().meta(), 0);
        jdbc.update("UPDATE atividade SET concluida = TRUE, concluida_em = TIMESTAMP WITH TIME ZONE "
                + "'2026-12-05 12:00:00+00' WHERE id = ?", projeto);
        jdbc.update("DELETE FROM app_meta WHERE chave = ?", Retroativo.MARCA);

        assertTrue(retroativo.executar());
        buscar("/api/resumo").andExpect(jsonPath("$.circuitos").value(m.circuitos()));
        assertEquals("2026-12-01", quando("perfect1"));
        assertEquals("2026-12-05", quando("finProj1"));
        buscar("/api/conquistas/novas").andExpect(jsonPath("$.length()").value(0));
        int conquistas = contar("conquista");

        assertFalse(retroativo.executar());
        assertEquals(conquistas, contar("conquista"));
        assertEquals(1, contar("dia_perfeito"));
        assertEquals(3, contar("registro"));
    }

    private String quando(String id) {
        return jdbc.queryForObject("SELECT CAST(desbloqueada_em AS VARCHAR) FROM conquista WHERE id = ?",
                String.class, id);
    }

    private int contar(String tabela) {
        return jdbc.queryForObject("SELECT count(*) FROM " + tabela, Integer.class);
    }

    private static LocalDate diaComLeituraEm(Missoes.Tipo tipo) {
        LocalDate dia = HOJE;
        while (Missoes.doDia(dia).meta(Categoria.LEITURA).tipo() != tipo) {
            dia = dia.plusDays(1);
        }
        return dia;
    }

    private int fecharDiaPerfeito(Missoes.DoDia m) throws Exception {
        int estudo = criarEstudo(50);
        int leitura = criarLeitura(500);
        int projeto = criarProjeto();
        int primeira = JsonPath.read(corpo(registrar(estudo, m.estudo().meta(), "")), "$.id");
        registrar(leitura, 60, ",\"paginaAtual\":15").andExpect(status().isCreated());
        registrar(projeto, m.projeto().meta(), "").andExpect(status().isCreated());
        return primeira;
    }

    private static String corpo(ResultActions resposta) throws Exception {
        return resposta.andReturn().getResponse().getContentAsString();
    }

    private void circuitos(int quantos) {
        jdbc.update("INSERT INTO dia_perfeito (data, circuitos, criado_em) VALUES (DATE '2020-01-01', ?, "
                + "CURRENT_TIMESTAMP)", quantos);
    }

    private void inserir(int atividade, LocalDate dia, int minutos, int paginas) {
        jdbc.update("INSERT INTO registro (atividade_id, data, minutos, paginas, unidades, criado_em) "
                + "VALUES (?, ?, ?, ?, 0, CURRENT_TIMESTAMP)", atividade, dia, minutos, paginas);
    }

    /** Registros nos últimos n dias (até ontem), direto no banco, para a ofensiva valer n. */
    private void ofensivaDe(int dias) throws Exception {
        int atividade = criar("{\"categoria\":\"ESTUDO\",\"nome\":\"Base " + dias
                + "\",\"unidade\":\"AULAS\",\"total\":9}");
        for (int n = 1; n <= dias; n++) {
            inserir(atividade, HOJE.minusDays(n), 1, 0);
        }
    }

    private void limpar() {
        for (String tabela : new String[] {"compra_bonus", "badge_comprado", "conquista", "dia_perfeito", "registro",
                "atividade"}) {
            jdbc.update("DELETE FROM " + tabela);
        }
    }
}
