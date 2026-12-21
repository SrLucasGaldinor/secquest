package com.secquest.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ClassPathResource;

/**
 * Regressão: "/" respondia 200 com corpo vazio. A página de boas-vindas é um encaminhamento (forward), que o
 * MockMvc não executa; por isso este teste sobe o servidor de verdade (porta aleatória, banco H2).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RaizDaTelaTest {

    @LocalServerPort
    int porta;

    @Test
    void raizEntregaOMesmoConteudoDoIndex() throws Exception {
        assumeTrue(new ClassPathResource("static/index.html").exists(),
                "tela não empacotada: rode com -Pempacotar");
        String raiz = baixar("/");
        assertTrue(raiz.contains("<div id=\"root\">"), "a raiz veio sem a tela");
        assertEquals(baixar("/index.html"), raiz);
    }

    private String baixar(String caminho) throws Exception {
        try (HttpClient cliente = HttpClient.newHttpClient()) {
            HttpRequest pedido = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + caminho)).build();
            HttpResponse<String> resposta = cliente.send(pedido, HttpResponse.BodyHandlers.ofString());
            assertEquals(200, resposta.statusCode());
            return resposta.body();
        }
    }
}
