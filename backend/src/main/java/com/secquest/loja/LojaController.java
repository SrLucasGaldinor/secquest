package com.secquest.loja;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** As compras devolvem a Loja atualizada, para a tela não precisar buscar de novo. */
@RestController
@RequestMapping("/api/loja")
public class LojaController {

    private final LojaService service;

    public LojaController(LojaService service) {
        this.service = service;
    }

    @GetMapping
    public LojaResposta estado() {
        return service.estado();
    }

    @PostMapping("/badges/{id}/comprar")
    public LojaResposta comprarBadge(@PathVariable String id) {
        return service.comprarBadge(id);
    }

    @PostMapping("/badges/{id}/equipar")
    public LojaResposta equipar(@PathVariable String id) {
        return service.equiparBadge(id);
    }

    @PostMapping("/badges/{id}/remover")
    public LojaResposta remover(@PathVariable String id) {
        return service.removerBadge(id);
    }

    @PostMapping("/bonus/{id}/comprar")
    public LojaResposta comprarBonus(@PathVariable String id) {
        return service.comprarBonus(id);
    }
}
