package com.secquest.http;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.ShallowEtagHeaderFilter;

/**
 * Os arquivos dentro do .jar têm todos a mesma data de modificação (1980), então "mudou desde a última vez?"
 * sempre responderia "não" e o navegador ficaria com o index.html e o sw.js antigos. Por isso a tela é revalidada
 * pelo conteúdo: o ETag é calculado a partir do corpo e o Last-Modified é desligado
 * (spring.web.resources.cache.use-last-modified=false). A API não entra: ela já sai com no-store.
 * A raiz "/" também não: ela só encaminha para o index.html e, filtrada, respondia com o corpo vazio.
 */
@Component
public class EtagDaTela extends ShallowEtagHeaderFilter {

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String caminho = request.getRequestURI();
        return caminho.equals("/") || caminho.equals("/api") || caminho.startsWith("/api/");
    }
}