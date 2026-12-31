package com.secquest.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/** Testes rápidos do filtro, sem Spring: como o nome da máquina é lido e o que ele faz sem Host. */
class ProtecaoDeOrigemTest {

    @ParameterizedTest
    @CsvSource({
            "localhost, localhost",
            "localhost:8080, localhost",
            "LOCALHOST, localhost",
            "LocalHost:8080, localhost",
            "127.0.0.1:8080, 127.0.0.1",
            "[::1]:8080, [::1]",
            "[::1], [::1]",
            "maquina.exemplo.test:8443, maquina.exemplo.test",
            "maquina.exemplo.test., maquina.exemplo.test",
            "'  localhost  ', localhost"})
    void nomeDoHostSemPortaEmMinusculas(String valor, String esperado) {
        assertEquals(esperado, ProtecaoDeOrigem.nomeDoHost(valor));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "exemplo-mal.com#localhost", "localhost@exemplo-mal.com", "localhost/x",
            "localhost:", "localhost:abc", "localhost:80:80", "[::1", "[::1]x", "[::1]:", "a b", "<script>",
            "localhost%00", "-localhost", ".", "localhost\\x"})
    void hostComFormatoInvalidoNaoViraNome(String valor) {
        assertNull(ProtecaoDeOrigem.nomeDoHost(valor));
    }

    @Test
    void hostAusenteNaoViraNome() {
        assertNull(ProtecaoDeOrigem.nomeDoHost(null));
    }

    @Test
    void nomeInteiroNuncaEhPrefixoDeOutro() {
        assertEquals("localhost.exemplo-mal.com", ProtecaoDeOrigem.nomeDoHost("localhost.exemplo-mal.com"));
        assertFalse(Set.of("localhost").contains(ProtecaoDeOrigem.nomeDoHost("localhost.exemplo-mal.com")));
    }

    @ParameterizedTest
    @CsvSource({
            "http://localhost:8080, localhost",
            "https://MAQUINA.exemplo.test:8443, maquina.exemplo.test",
            "http://[::1]:8080, [::1]"})
    void nomeDaOrigemIgnoraEsquemaEPorta(String origin, String esperado) {
        assertEquals(esperado, ProtecaoDeOrigem.nomeDaOrigem(origin));
    }

    @ParameterizedTest
    @ValueSource(strings = {"null", "", "lixo", "localhost", "ftp://localhost", "chrome-extension://abc",
            "http://", "https://exemplo_ruim.test"})
    void origemInvalidaOuNulaNaoViraNome(String origin) {
        assertNull(ProtecaoDeOrigem.nomeDaOrigem(origin));
    }

    @Test
    void listaIgnoraEntradasInvalidasENuncaAceitaCuringa() {
        Set<String> nomes = ProtecaoDeOrigem.lerLista(
                "*, https://x.test, a/b, , com espaco.test, *.exemplo.test, ok.exemplo.test:8443, Maquina.Exemplo.Test.");
        assertEquals(Set.of("maquina.exemplo.test"), nomes);
    }

    @Test
    void listaVaziaOuAusenteNaoPermiteNada() {
        assertTrue(ProtecaoDeOrigem.lerLista("").isEmpty());
        assertTrue(ProtecaoDeOrigem.lerLista("   ").isEmpty());
        assertTrue(ProtecaoDeOrigem.lerLista(null).isEmpty());
    }

    @Test
    void listaAceitaVariosNomes() {
        assertEquals(Set.of("a.exemplo.test", "b.exemplo.test"),
                ProtecaoDeOrigem.lerLista("a.exemplo.test, B.exemplo.test"));
    }

    @Test
    void textoDoLogSaiSemCaracteresPerigososECortado() {
        assertEquals("a?b?c", ProtecaoDeOrigem.paraOLog("a\nb\rc"));
        assertEquals("(ausente)", ProtecaoDeOrigem.paraOLog(null));
        assertEquals(100, ProtecaoDeOrigem.paraOLog("x".repeat(500)).length());
        assertEquals("host.exemplo:8080-x_[y]", ProtecaoDeOrigem.paraOLog("host.exemplo:8080-x_[y]"));
        assertFalse(ProtecaoDeOrigem.paraOLog("<script>%0d%0a").contains("<"));
    }

    @Test
    void semHostRecusaComTextoFixoEComOsTresCabecalhos() throws Exception {
        MockHttpServletRequest pedido = new MockHttpServletRequest("GET", "/api/saude");
        MockHttpServletResponse resposta = new MockHttpServletResponse();
        MockFilterChain cadeia = new MockFilterChain();

        new ProtecaoDeOrigem("").doFilter(pedido, resposta, cadeia);

        assertEquals(403, resposta.getStatus());
        assertNull(cadeia.getRequest(), "o pedido não pode seguir adiante");
        assertEquals(ProtecaoDeOrigem.TEXTO_HOST, resposta.getContentAsString(java.nio.charset.StandardCharsets.UTF_8));
        assertEquals("text/plain;charset=UTF-8", resposta.getContentType());
        assertEquals("nosniff", resposta.getHeader("X-Content-Type-Options"));
        assertEquals("DENY", resposta.getHeader("X-Frame-Options"));
        assertEquals("frame-ancestors 'none'", resposta.getHeader("Content-Security-Policy"));
    }

    @Test
    void hostEmBrancoTambemEhRecusado() throws Exception {
        MockHttpServletRequest pedido = new MockHttpServletRequest("GET", "/");
        pedido.addHeader("Host", "");
        MockHttpServletResponse resposta = new MockHttpServletResponse();

        new ProtecaoDeOrigem("").doFilter(pedido, resposta, new MockFilterChain());

        assertEquals(403, resposta.getStatus());
    }

    @Test
    void cabecalhosDeEncaminhamentoNaoSubstituemOHost() throws Exception {
        // Host do atacante com X-Forwarded-Host e Forwarded dizendo "localhost": continua recusado.
        MockHttpServletRequest enganado = new MockHttpServletRequest("GET", "/api/saude");
        enganado.addHeader("Host", "exemplo-mal.test");
        enganado.addHeader("X-Forwarded-Host", "localhost");
        enganado.addHeader("Forwarded", "host=localhost");
        MockHttpServletResponse recusada = new MockHttpServletResponse();
        MockFilterChain cadeiaRecusada = new MockFilterChain();
        new ProtecaoDeOrigem("").doFilter(enganado, recusada, cadeiaRecusada);
        assertEquals(403, recusada.getStatus());
        assertNull(cadeiaRecusada.getRequest());

        // E o contrário: Host bom com X-Forwarded-Host estranho não atrapalha.
        MockHttpServletRequest normal = new MockHttpServletRequest("GET", "/api/saude");
        normal.addHeader("Host", "localhost:8080");
        normal.addHeader("X-Forwarded-Host", "exemplo-mal.test");
        MockHttpServletResponse aceita = new MockHttpServletResponse();
        MockFilterChain cadeiaAceita = new MockFilterChain();
        new ProtecaoDeOrigem("").doFilter(normal, aceita, cadeiaAceita);
        assertEquals(200, aceita.getStatus());
        assertNotNull(cadeiaAceita.getRequest());
    }
}
