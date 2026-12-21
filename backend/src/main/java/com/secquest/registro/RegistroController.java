package com.secquest.registro;

import com.secquest.regras.Categoria;
import com.secquest.regras.RegrasDeRegistro;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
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
@RequestMapping("/api/registros")
public class RegistroController {

    public record NovoRegistro(Long atividadeId, Integer minutos, String nota, Integer unidadesConcluidas,
            Integer paginaAtual) {
    }

    public record EdicaoDeRegistro(Integer minutos, String nota) {
    }

    private final RegistroService service;

    public RegistroController(RegistroService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroResposta registrar(@RequestBody NovoRegistro dados) {
        return service.registrar(dados.atividadeId(), dados.minutos(), dados.nota(),
                new RegrasDeRegistro.Informado(dados.unidadesConcluidas(), dados.paginaAtual()));
    }

    @GetMapping
    public List<RegistroResposta> listar(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dia) {
        return service.listar(mes, dia);
    }

    @GetMapping("/previa")
    public PreviaResposta previa(@RequestParam Categoria categoria, @RequestParam Integer minutos,
            @RequestParam(required = false) Integer paginas) {
        return service.previa(categoria, minutos, paginas);
    }

    @PatchMapping("/{id}")
    public RegistroResposta editar(@PathVariable Long id, @RequestBody EdicaoDeRegistro dados) {
        return service.editar(id, dados.minutos(), dados.nota());
    }
}
