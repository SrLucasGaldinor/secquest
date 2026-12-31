package com.secquest.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Proteção contra requisições de outros sites (filtro ProtecaoDeOrigem), com a aplicação inteira sobre H2.
 * O nome da máquina da lista é FALSO (maquina.exemplo.test). Sem cabeçalho Host nos pedidos, o filtro só de teste
 * HostPadraoNosTestes põe "localhost"; a ausência de Host é testada em ProtecaoDeOrigemTest.
 */
@TestPropertySource(properties = "app.hosts-permitidos=maquina.exemplo.test")
class ProtecaoDeOrigemApiTest extends ApiTest {

    private static final String TEXTO_HOST =
            "Acesso negado: o nome deste servidor não está na lista permitida. Veja o README, seção 7.";
    private static final String TEXTO_ORIGEM = "Requisição bloqueada: ela não veio desta página.";
    private static final String SITE_MALICIOSO = "https://site-malicioso.exemplo.test";

    private static final List<String> TABELAS = List.of("atividade", "registro", "descanso", "badge_comprado",
            "compra_bonus", "conquista", "dia_perfeito");

    // ---------------------------------------------------------------- Regra 1: Host

    @ParameterizedTest
    @ValueSource(strings = {"localhost", "localhost:8080", "LOCALHOST", "127.0.0.1:8080", "[::1]:8080",
            "maquina.exemplo.test", "maquina.exemplo.test:8443", "MAQUINA.EXEMPLO.TEST", "maquina.exemplo.test."})
    void hostPermitidoEhAceito(String host) throws Exception {
        mockMvc.perform(get("/api/saude").header("Host", host)).andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"exemplo-mal.test", "outra.exemplo.test:8443", "localhost.exemplo-mal.com",
            "exemplo-mal.com#localhost", "localhost@exemplo-mal.com", "maquina.exemplo.test.exemplo-mal.com",
            "xmaquina.exemplo.test", "", "   ", "localhost:", "[::2]:8080", "<script>alert(1)</script>"})
    void hostForaDaListaEhRecusadoComTextoFixo(String host) throws Exception {
        mockMvc.perform(get("/api/saude").header("Host", host))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType("text/plain;charset=UTF-8"))
                .andExpect(content().string(TEXTO_HOST));
    }

    @Test
    void hostRecusadoVaiParaTodosOsMetodosECaminhos() throws Exception {
        for (String caminho : new String[] {"/", "/index.html", "/sw.js", "/manifest.webmanifest", "/api/resumo"}) {
            mockMvc.perform(get(caminho).header("Host", "exemplo-mal.test")).andExpect(status().isForbidden());
        }
        mockMvc.perform(options("/api/descansos").header("Host", "exemplo-mal.test"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/descansos").header("Host", "exemplo-mal.test")).andExpect(status().isForbidden());
    }

    // ---------------------------------------------------------------- Regra 2: origem (rotas que alteram dados)

    /** As 10 rotas que alteram dados: método, caminho (com {atividade} e {registro}) e corpo. */
    record Rota(String metodo, String caminho, String corpo) {
        @Override
        public String toString() {
            return metodo + " " + caminho;
        }
    }

    static List<Rota> rotas() {
        return List.of(
                new Rota("POST", "/api/atividades",
                        "{\"categoria\":\"ESTUDO\",\"nome\":\"Outro\",\"unidade\":\"AULAS\",\"total\":5}"),
                new Rota("PATCH", "/api/atividades/{atividade}", "{\"nome\":\"Renomeada\"}"),
                new Rota("POST", "/api/conquistas/avisadas", "{\"ids\":[]}"),
                new Rota("POST", "/api/descansos", null),
                new Rota("POST", "/api/loja/badges/qualquer/comprar", null),
                new Rota("POST", "/api/loja/badges/qualquer/equipar", null),
                new Rota("POST", "/api/loja/badges/qualquer/remover", null),
                new Rota("POST", "/api/loja/bonus/qualquer/comprar", null),
                new Rota("POST", "/api/registros", "{\"atividadeId\":{atividade},\"minutos\":30}"),
                new Rota("PATCH", "/api/registros/{registro}", "{\"minutos\":45}"));
    }

    /** Cada pedido hostil: os cabeçalhos que um navegador mandaria a partir de outro site. */
    static List<String[]> pedidosHostis() {
        return List.of(
                new String[] {"Sec-Fetch-Site", "cross-site"},
                new String[] {"Sec-Fetch-Site", "same-site"},
                new String[] {"Origin", SITE_MALICIOSO},
                new String[] {"Origin", "null"});
    }

    static Stream<Arguments> rotasEPedidosHostis() {
        List<Arguments> todos = new ArrayList<>();
        for (Rota rota : rotas()) {
            for (String[] cabecalho : pedidosHostis()) {
                todos.add(Arguments.of(rota, cabecalho[0], cabecalho[1]));
            }
        }
        return todos.stream();
    }

    @ParameterizedTest(name = "{0} com {1}: {2}")
    @MethodSource("rotasEPedidosHostis")
    void rotaQueAlteraDadosRecusaOutroSiteESemGravarNada(Rota rota, String cabecalho, String valor) throws Exception {
        int atividade = criarEstudo(10);
        int registro = idDe(registrar(atividade, 20, "").andExpect(status().isCreated()));
        String antes = estadoDoBanco();

        ResultActions resposta = mockMvc.perform(pedido(rota, atividade, registro).header(cabecalho, valor));

        resposta.andExpect(status().isForbidden()).andExpect(content().string(TEXTO_ORIGEM));
        assertEquals(antes, estadoDoBanco(), "nenhuma linha pode ser criada ou alterada");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rotas")
    void mesmaRotaSemCabecalhosHostisNaoEhBarradaPeloFiltro(Rota rota) throws Exception {
        int atividade = criarEstudo(10);
        int registro = idDe(registrar(atividade, 20, "").andExpect(status().isCreated()));

        // Controle: sem Origin e sem Sec-Fetch-Site (cliente que não é navegador) a rota responde de verdade.
        int codigo = mockMvc.perform(pedido(rota, atividade, registro)).andReturn().getResponse().getStatus();

        assertNotEquals(403, codigo);
    }

    @Test
    void metodosPutEDeleteTambemSaoConferidos() throws Exception {
        mockMvc.perform(put("/api/atividades/1").header("Sec-Fetch-Site", "cross-site"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/registros/1").header("Origin", SITE_MALICIOSO))
                .andExpect(status().isForbidden());
        // Do próprio site, o filtro deixa passar e quem responde é a rota (que não existe: 405).
        mockMvc.perform(delete("/api/registros/1").header("Sec-Fetch-Site", "same-origin"))
                .andExpect(status().isMethodNotAllowed());
    }

    // ---------------------------------------------------------------- caminhos que continuam funcionando

    @ParameterizedTest
    @ValueSource(strings = {"same-origin", "none", "SAME-ORIGIN"})
    void secFetchSiteDaPropriaOrigemPassa(String valor) throws Exception {
        descansoPossivel();
        mockMvc.perform(post("/api/descansos").header("Sec-Fetch-Site", valor)).andExpect(status().isCreated());
    }

    @Test
    void secFetchSiteVenceOOrigin() throws Exception {
        descansoPossivel();
        // O navegador preenche Sec-Fetch-Site sozinho; quando ele existe, é ele que decide.
        mockMvc.perform(post("/api/descansos").header("Sec-Fetch-Site", "same-origin")
                .header("Origin", SITE_MALICIOSO)).andExpect(status().isCreated());
    }

    @Test
    void originComOMesmoNomeDoHostPassa() throws Exception {
        descansoPossivel();
        mockMvc.perform(post("/api/descansos").header("Host", "localhost:8080")
                .header("Origin", "http://localhost:8080")).andExpect(status().isCreated());
    }

    @Test
    void acessoPeloNomeDaListaComHostEOriginDoTailscaleServe() throws Exception {
        descansoPossivel();
        mockMvc.perform(get("/api/saude").header("Host", "maquina.exemplo.test:8443")).andExpect(status().isOk());
        mockMvc.perform(post("/api/descansos").header("Host", "maquina.exemplo.test:8443")
                .header("Origin", "https://maquina.exemplo.test:8443")).andExpect(status().isCreated());
    }

    @Test
    void originDeOutroNomeQueNaoEhOHostEhRecusada() throws Exception {
        mockMvc.perform(post("/api/descansos").header("Host", "maquina.exemplo.test:8443")
                .header("Origin", "https://localhost:8443")).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/descansos").header("Host", "localhost:8080")
                .header("Origin", "http://localhost.exemplo-mal.test:8080")).andExpect(status().isForbidden());
    }

    @Test
    void originComOutraPortaMasMesmoNomePassa_LimiteConhecido() throws Exception {
        descansoPossivel();
        // A regra do Origin compara só o nome da máquina (esquema e porta são ignorados). É um risco residual
        // documentado: outro app no mesmo nome e outra porta passaria quando o navegador não manda Sec-Fetch-Site.
        mockMvc.perform(post("/api/descansos").header("Host", "localhost:8080")
                .header("Origin", "http://localhost:9999")).andExpect(status().isCreated());
    }

    @Test
    void semNenhumDosDoisCabecalhosPassa() throws Exception {
        descansoPossivel();
        mockMvc.perform(post("/api/descansos")).andExpect(status().isCreated());
    }

    // ---------------------------------------------------------------- GET, CORS e pré-voo

    @Test
    void getDeOutroSiteNaoEhBarradoPelaRegraDaOrigem() throws Exception {
        for (String rota : new String[] {"/api/saude", "/api/resumo", "/api/atividades", "/api/loja"}) {
            mockMvc.perform(get(rota).header("Sec-Fetch-Site", "cross-site")).andExpect(status().isOk());
            mockMvc.perform(get(rota).header("Origin", SITE_MALICIOSO)).andExpect(status().isOk());
        }
    }

    @Test
    void naoHaCorsEntaoOutroSiteNaoConsegueLerAResposta() throws Exception {
        mockMvc.perform(get("/api/resumo").header("Origin", SITE_MALICIOSO))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Credentials"));
        mockMvc.perform(post("/api/descansos").header("Origin", "http://localhost"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void preVooDeOutroSiteNaoRecebeAllowOrigin() throws Exception {
        for (String rota : new String[] {"/api/descansos", "/api/resumo", "/api/loja/bonus/x/comprar"}) {
            mockMvc.perform(options(rota)
                            .header("Origin", SITE_MALICIOSO)
                            .header("Access-Control-Request-Method", "POST")
                            .header("Access-Control-Request-Headers", "content-type"))
                    .andExpect(header().doesNotExist("Access-Control-Allow-Origin"))
                    .andExpect(header().doesNotExist("Access-Control-Allow-Methods"))
                    .andExpect(header().doesNotExist("Access-Control-Allow-Headers"));
        }
    }

    // ---------------------------------------------------------------- cabeçalhos de defesa

    @Test
    void osTresCabecalhosDeDefesaApareceNaApiNaTelaENaRecusa() throws Exception {
        defesa(mockMvc.perform(get("/api/saude")).andExpect(status().isOk()));
        defesa(mockMvc.perform(get("/api/saude").header("Host", "exemplo-mal.test")).andExpect(status().isForbidden()));
        defesa(mockMvc.perform(post("/api/descansos").header("Sec-Fetch-Site", "cross-site"))
                .andExpect(status().isForbidden()));
        // Erro da própria rota (400) e rota inexistente (404) também.
        defesa(enviar("/api/atividades", "{}").andExpect(status().isBadRequest()));
        defesa(mockMvc.perform(get("/api/nao-existe")).andExpect(status().isNotFound()));
        // Tela: um caminho da tela que não existe responde 404 (sempre roda) ...
        defesa(mockMvc.perform(get("/nao-existe.js")).andExpect(status().isNotFound()));
    }

    @Test
    void osTresCabecalhosDeDefesaApareceNosArquivosDaTelaQuandoOPacoteTemATela() throws Exception {
        // ... e os arquivos reais da tela, só quando o pacote foi montado com frontend/dist (mvnw -Pempacotar test).
        assumeTrue(new ClassPathResource("static/index.html").exists());
        for (String caminho : new String[] {"/index.html", "/sw.js", "/manifest.webmanifest"}) {
            defesa(mockMvc.perform(get(caminho)).andExpect(status().isOk()));
        }
    }

    // ---------------------------------------------------------------- apoio

    /** O bloqueio semanal só vale num dia sem registro depois de um dia com registro: ontem estudou, hoje não. */
    private void descansoPossivel() throws Exception {
        agoraE("2026-12-15T15:00:00Z");
        registrar(criarEstudo(5), 10, "").andExpect(status().isCreated());
        agoraE("2026-12-16T15:00:00Z");
    }

    private static void defesa(ResultActions resposta) throws Exception {
        resposta.andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Content-Security-Policy", "frame-ancestors 'none'"));
    }

    private static MockHttpServletRequestBuilder pedido(Rota rota, int atividade, int registro) {
        String caminho = rota.caminho().replace("{atividade}", String.valueOf(atividade))
                .replace("{registro}", String.valueOf(registro));
        MockHttpServletRequestBuilder construtor = switch (rota.metodo()) {
            case "POST" -> post(caminho);
            case "PATCH" -> patch(caminho);
            default -> throw new IllegalArgumentException(rota.metodo());
        };
        if (rota.corpo() != null) {
            construtor.contentType(MediaType.APPLICATION_JSON)
                    .content(rota.corpo().replace("{atividade}", String.valueOf(atividade)));
        }
        return construtor;
    }

    private static int idDe(ResultActions resposta) throws Exception {
        return com.jayway.jsonpath.JsonPath.read(resposta.andReturn().getResponse().getContentAsString(), "$.id");
    }

    /** Todas as linhas de todas as tabelas que as rotas podem tocar, como texto, para comparar antes e depois. */
    private String estadoDoBanco() {
        StringBuilder texto = new StringBuilder();
        for (String tabela : TABELAS) {
            texto.append(tabela).append('=').append(jdbc.queryForList("SELECT * FROM " + tabela + " ORDER BY 1"))
                    .append('\n');
        }
        return texto.toString();
    }
}
