package com.secquest.atividade;

import com.secquest.regras.Categoria;
import com.secquest.regras.Unidade;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/atividades")
public class AtividadeController {

    public record NovaAtividade(Categoria categoria, String nome, Unidade unidade, Integer total,
            BigDecimal estimativaHoras) {
    }

    /** Campo ausente não muda. concluida vale só para Projeto. */
    public record EdicaoDeAtividade(String nome, Integer total, Boolean concluida) {
    }

    private final AtividadeService service;

    public AtividadeController(AtividadeService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AtividadeResposta criar(@RequestBody NovaAtividade dados) {
        return service.criar(dados.categoria(), dados.nome(), dados.unidade(), dados.total(),
                dados.estimativaHoras());
    }

    @GetMapping
    public List<AtividadeResposta> listar(
            @RequestParam(required = false) Categoria categoria,
            @RequestParam(required = false) Boolean concluida) {
        return service.listar(categoria, concluida);
    }

    @GetMapping("/{id}")
    public DetalheDaAtividade detalhar(@PathVariable Long id) {
        return service.detalhar(id);
    }

    @PatchMapping("/{id}")
    public AtividadeResposta editar(@PathVariable Long id, @RequestBody EdicaoDeAtividade dados) {
        return service.editar(id, dados.nome(), dados.total(), dados.concluida());
    }
}
