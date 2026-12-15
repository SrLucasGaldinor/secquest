package com.secquest.http;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Toda resposta de /api/** sai com {@code Cache-Control: no-store}: os dados de estudo mudam a
 * cada registro e nunca podem ser reaproveitados pelo navegador, por um proxy ou pelo service worker.
 * O cabeçalho é colocado antes do controller rodar, então vale também para respostas de erro (400, 404, 409, 503).
 */
@Component
public class SemCacheNaApi extends OncePerRequestFilter {

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String caminho = request.getRequestURI();
        return !(caminho.equals("/api") || caminho.startsWith("/api/"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain cadeia)
            throws ServletException, IOException {
        response.setHeader(HttpHeaders.CACHE_CONTROL, CacheControl.noStore().getHeaderValue());
        cadeia.doFilter(request, response);
    }
}
