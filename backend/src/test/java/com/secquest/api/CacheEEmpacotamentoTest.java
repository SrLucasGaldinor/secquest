package com.secquest.api;

import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
}
