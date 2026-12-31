package com.secquest.http;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Não há login, então a única prova de que um pedido é legítimo é de onde ele vem. Este filtro confere duas coisas.
 *
 * <p><b>Regra 1, o cabeçalho Host (todos os métodos).</b> Barra o DNS rebinding: a página de um atacante usa um
 * domínio que passa a apontar para 127.0.0.1 e o navegador a trata como "do mesmo site" que o app. O IP é o
 * nosso, mas o Host continua sendo o do atacante. Só passam localhost, 127.0.0.1, [::1] e os nomes de
 * {@code app.hosts-permitidos} (o nome da máquina no Tailscale, para o celular).
 *
 * <p><b>Regra 2, a origem do pedido (só POST, PUT, PATCH e DELETE).</b> Barra o CSRF: outra página manda o
 * navegador enviar um pedido que altera dados. Vale o {@code Sec-Fetch-Site}, que o navegador preenche sozinho e
 * a página não consegue forjar; se ele não existir, vale o {@code Origin}. Sem nenhum dos dois, o pedido não veio
 * de um navegador (curl, scripts, testes) e passa.
 *
 * <p>Também coloca três cabeçalhos de defesa em toda resposta. O {@code frame-ancestors 'none'} impede que a tela
 * seja aberta dentro de um iframe de outro site (clickjacking), coisa que a Regra 2 não pega, porque o clique
 * partiria da própria origem do app. Não há CORS de propósito: sem {@code Access-Control-Allow-Origin}, outro site
 * não consegue ler as respostas.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ProtecaoDeOrigem extends OncePerRequestFilter {

    private static final Logger LOG = LoggerFactory.getLogger(ProtecaoDeOrigem.class);

    private static final Set<String> SEMPRE_PERMITIDOS = Set.of("localhost", "127.0.0.1", "[::1]");
    private static final Set<String> METODOS_QUE_ALTERAM = Set.of("POST", "PUT", "PATCH", "DELETE");
    private static final Pattern NOME_VALIDO = Pattern.compile("[a-z0-9]([a-z0-9.-]*[a-z0-9])?");
    private static final Pattern PORTA = Pattern.compile("\\d{1,5}");
    private static final Pattern CARACTERES_FORA_DO_LOG = Pattern.compile("[^A-Za-z0-9.:\\-_\\[\\]]");

    static final String TEXTO_HOST = "Acesso negado: o nome deste servidor não está na lista permitida. Veja o README, seção 7.";
    static final String TEXTO_ORIGEM = "Requisição bloqueada: ela não veio desta página.";

    private final Set<String> hostsPermitidos;

    public ProtecaoDeOrigem(@Value("${app.hosts-permitidos:}") String lista) {
        Set<String> todos = new HashSet<>(SEMPRE_PERMITIDOS);
        todos.addAll(lerLista(lista));
        this.hostsPermitidos = Set.copyOf(todos);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain cadeia)
            throws ServletException, IOException {
        // Vão antes de qualquer recusa, para valer também nas respostas 403.
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Content-Security-Policy", "frame-ancestors 'none'");

        // Cabeçalho bruto: X-Forwarded-Host e Forwarded não são confiáveis aqui.
        String hostBruto = request.getHeader("Host");
        String host = nomeDoHost(hostBruto);
        if (host == null || !hostsPermitidos.contains(host)) {
            LOG.warn("Requisição recusada: Host '{}' fora da lista. Se este é o nome da sua máquina no Tailscale, "
                    + "adicione-o em app.hosts-permitidos (ou na variável SECQUEST_HOSTS_PERMITIDOS) e reinicie o app.",
                    paraOLog(hostBruto));
            recusar(response, TEXTO_HOST);
            return;
        }

        if (METODOS_QUE_ALTERAM.contains(request.getMethod().toUpperCase(Locale.ROOT))
                && !veioDestaPagina(request, host)) {
            recusar(response, TEXTO_ORIGEM);
            return;
        }
        cadeia.doFilter(request, response);
    }

    /** Regra 2: true se o pedido que altera dados pode seguir; false (com aviso no log) se veio de outro site. */
    private boolean veioDestaPagina(HttpServletRequest request, String host) {
        String fetchSite = request.getHeader("Sec-Fetch-Site");
        if (fetchSite != null) {
            String valor = fetchSite.trim().toLowerCase(Locale.ROOT);
            if (valor.equals("same-origin") || valor.equals("none")) {
                return true;
            }
            avisarOrigem(request, "Sec-Fetch-Site", fetchSite);
            return false;
        }
        String origin = request.getHeader("Origin");
        if (origin != null) {
            if (host.equals(nomeDaOrigem(origin))) {
                return true;
            }
            avisarOrigem(request, "Origin", origin);
            return false;
        }
        return true;
    }

    private static void avisarOrigem(HttpServletRequest request, String cabecalho, String valor) {
        LOG.warn("Requisição {} {} recusada: {} '{}' não é da própria página.", request.getMethod(),
                paraOLog(request.getRequestURI()), cabecalho, paraOLog(valor));
    }

    private static void recusar(HttpServletResponse response, String texto) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("text/plain;charset=UTF-8");
        response.getOutputStream().write(texto.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Nome da máquina de um cabeçalho Host: minúsculas, sem porta e sem ponto final; IPv6 mantém os colchetes
     * ("[::1]:8080" vira "[::1]"). Devolve null se o valor não tiver o formato de um Host, o que inclui "#", "@",
     * "/" e espaços: o nome tem de ser inteiro, então "localhost@x.com" nunca vira "localhost".
     */
    static String nomeDoHost(String valor) {
        if (valor == null) {
            return null;
        }
        String host = valor.trim().toLowerCase(Locale.ROOT);
        String nome;
        String porta = null; // null = sem porta; "" (dois pontos sem número) é inválido
        if (host.startsWith("[")) {
            int fim = host.indexOf(']');
            if (fim < 0) {
                return null;
            }
            nome = host.substring(0, fim + 1);
            String resto = host.substring(fim + 1);
            if (!resto.isEmpty()) {
                if (!resto.startsWith(":")) {
                    return null;
                }
                porta = resto.substring(1);
            }
            if (!nome.substring(1, nome.length() - 1).matches("[0-9a-f:.]+")) {
                return null;
            }
        } else {
            int doisPontos = host.indexOf(':');
            if (doisPontos >= 0) {
                if (host.indexOf(':', doisPontos + 1) >= 0) {
                    return null;
                }
                porta = host.substring(doisPontos + 1);
                nome = host.substring(0, doisPontos);
            } else {
                nome = host;
            }
            nome = tirarPontoFinal(nome);
            if (!NOME_VALIDO.matcher(nome).matches()) {
                return null;
            }
        }
        if (porta != null && !PORTA.matcher(porta).matches()) {
            return null;
        }
        return nome;
    }

    /** Nome da máquina de um cabeçalho Origin (esquema e porta são ignorados); null se for inválida ou "null". */
    static String nomeDaOrigem(String origin) {
        try {
            URI uri = new URI(origin.trim());
            String esquema = uri.getScheme();
            if (esquema == null || !(esquema.equalsIgnoreCase("http") || esquema.equalsIgnoreCase("https"))) {
                return null;
            }
            if (uri.getHost() == null) {
                return null;
            }
            return tirarPontoFinal(uri.getHost().toLowerCase(Locale.ROOT));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Lê a lista de nomes (separados por vírgula, sem esquema, porta ou caminho). Entrada inválida é ignorada com um
     * aviso no log e nunca é aceita (nada de curinga); o app sobe do mesmo jeito.
     */
    static Set<String> lerLista(String lista) {
        Set<String> nomes = new HashSet<>();
        if (lista == null || lista.isBlank()) {
            return nomes;
        }
        for (String parte : lista.split(",", -1)) {
            String nome = tirarPontoFinal(parte.trim().toLowerCase(Locale.ROOT));
            String motivo = motivoDeRecusa(nome);
            if (motivo == null) {
                nomes.add(nome);
            } else {
                LOG.warn("app.hosts-permitidos: entrada '{}' ignorada ({}). Use só o nome da máquina, "
                        + "sem esquema, porta, caminho ou curinga.", paraOLog(parte), motivo);
            }
        }
        return nomes;
    }

    private static String motivoDeRecusa(String nome) {
        if (nome.isEmpty()) {
            return "vazia";
        }
        if (nome.contains("*")) {
            return "curinga não é aceito";
        }
        if (nome.contains("://")) {
            return "não leva esquema";
        }
        if (nome.contains("/")) {
            return "não leva caminho";
        }
        if (nome.chars().anyMatch(Character::isWhitespace)) {
            return "tem espaço";
        }
        if (!NOME_VALIDO.matcher(nome).matches()) {
            return "caracteres fora de letras, números, ponto e hífen";
        }
        return null;
    }

    private static String tirarPontoFinal(String nome) {
        return nome.endsWith(".") ? nome.substring(0, nome.length() - 1) : nome;
    }

    /** Só o que é seguro de gravar no log: letras, números e . : - _ [ ], no máximo 100 caracteres. */
    static String paraOLog(String valor) {
        if (valor == null) {
            return "(ausente)";
        }
        String limpo = CARACTERES_FORA_DO_LOG.matcher(valor).replaceAll("?");
        return limpo.length() > 100 ? limpo.substring(0, 100) : limpo;
    }
}
