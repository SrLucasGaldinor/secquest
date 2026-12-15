package com.secquest.resumo;

import com.secquest.regras.Titulos;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ResumoController {

    private final ResumoService service;

    public ResumoController(ResumoService service) {
        this.service = service;
    }

    @GetMapping("/api/resumo")
    public ResumoResposta resumo() {
        return service.resumo();
    }

    /** Lista dos títulos em ordem de nível, para a tela do Herói não repetir a lista. */
    @GetMapping("/api/titulos")
    public List<String> titulos() {
        return Titulos.TODOS;
    }
}
