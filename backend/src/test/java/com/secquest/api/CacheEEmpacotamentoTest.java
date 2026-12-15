package com.secquest.api;

import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;

/** Cabeçalhos de cache e entrega da tela empacotada. Tudo sobre H2, sem tocar o PostgreSQL da máquina. */
class CacheEEmpacotamentoTest extends ApiTest {

    @Test
    void respostasDeSucessoDaApiSaemComNoStore() throws Exception {
        for (String rota : new String[] {"/api/resumo", "/api/atividades", "/api/registros?dia=2026-12-16",
                "/api/descansos?mes=2026-12", "/api/titulos", "/api/saude"}) {
            buscar(rota).andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"));
        }
    }

    @Test
    void respostasDeErroDaApiTambemSaemComNoStore() throws Exception {
        erro(buscar("/api/nao-existe"), 404);
        buscar("/api/nao-existe").andExpect(header().string("Cache-Control", "no-store"));
        enviar("/api/atividades", "{}").andExpect(status().isBadRequest())
                .andExpect(header().string("Cache-Control", "no-store"));
    }

    @Test
    void rotaDeApiInexistenteDevolveJsonDeErro404() throws Exception {
        erro(buscar("/api/nao-existe"), 404);
        buscar("/api/nao-existe").andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    /**
     * Só roda quando o pacote foi montado com frontend/dist (mvnw -Pempacotar test);
     * no "mvnw test" comum não há tela no classpath e o teste é ignorado.
     */
    @Test
    void raizServeATelaEmpacotadaERevalidaOsArquivosEstaticos() throws Exception {
        assumeTrue(new ClassPathResource("static/index.html").exists(),
                "tela não empacotada: rode com -Pempacotar");
        // "/" é a página de boas-vindas: o Spring a encaminha para index.html (o navegador nem percebe).
        buscar("/").andExpect(status().isOk()).andExpect(forwardedUrl("index.html"));
        buscar("/index.html").andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("<div id=\"root\">")))
                .andExpect(header().string("Cache-Control", "no-cache"));
        buscar("/manifest.webmanifest").andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/manifest+json"));
        buscar("/sw.js").andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-cache"));
    }

    /**
     * Regressão: no .jar todo arquivo tem a data de 1980. Sem ETag pelo conteúdo, o navegador receberia 304
     * para um sw.js novo e nunca atualizaria o app instalado.
     */
    @Test
    void arquivosDaTelaSaemComEtagDoConteudoESemLastModified() throws Exception {
        assumeTrue(new ClassPathResource("static/index.html").exists(),
                "tela não empacotada: rode com -Pempacotar");
        for (String arquivo : new String[] {"/index.html", "/sw.js"}) {
            var resposta = buscar(arquivo).andExpect(status().isOk())
                    .andExpect(header().exists("ETag"))
                    .andExpect(header().doesNotExist("Last-Modified"))
                    .andReturn().getResponse();
            String etag = resposta.getHeader("ETag");
            mockMvc.perform(get(arquivo).header("If-None-Match", etag)).andExpect(status().isNotModified());
            mockMvc.perform(get(arquivo).header("If-None-Match", "\"outro\"")).andExpect(status().isOk());
        }
        buscar("/api/resumo").andExpect(header().doesNotExist("ETag"));
    }
}