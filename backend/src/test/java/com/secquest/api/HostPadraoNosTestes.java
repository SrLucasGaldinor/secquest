package com.secquest.api;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.Set;
import org.springframework.core.Ordered;
import org.springframework.core.PriorityOrdered;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Só existe nos testes. Todo navegador e todo curl mandam o cabeçalho Host; o MockMvc não manda. Como o filtro
 * ProtecaoDeOrigem recusa pedido sem Host, este filtro coloca {@code Host: localhost} nas requisições dos testes
 * que não trazem nenhum, para os testes de API e de saúde continuarem como eram. Quem quer outro Host (ou um Host
 * em branco) usa {@code .header("Host", ...)}, que vale mais. Como é PriorityOrdered, roda antes do ProtecaoDeOrigem.
 * A ausência de Host é testada direto no filtro de produção, sem passar por aqui.
 */
@Component
class HostPadraoNosTestes extends OncePerRequestFilter implements PriorityOrdered {

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain cadeia)
            throws ServletException, IOException {
        if (request.getHeader("Host") != null) {
            cadeia.doFilter(request, response);
            return;
        }
        cadeia.doFilter(new HttpServletRequestWrapper(request) {
            @Override
            public String getHeader(String nome) {
                return "Host".equalsIgnoreCase(nome) ? "localhost" : super.getHeader(nome);
            }

            @Override
            public Enumeration<String> getHeaders(String nome) {
                return "Host".equalsIgnoreCase(nome)
                        ? Collections.enumeration(Set.of("localhost")) : super.getHeaders(nome);
            }

            @Override
            public Enumeration<String> getHeaderNames() {
                Set<String> nomes = new LinkedHashSet<>(Collections.list(super.getHeaderNames()));
                nomes.add("Host");
                return Collections.enumeration(nomes);
            }
        }, response);
    }
}
