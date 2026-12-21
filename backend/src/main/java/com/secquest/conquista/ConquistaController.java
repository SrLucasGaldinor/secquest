package com.secquest.conquista;

import com.secquest.regras.DadoInvalidoException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * O aviso de conquista não vem na resposta do registro: a tela busca as novas e só as marca depois de
 * mostrar. Assim o aviso não se perde se o app for fechado logo após salvar.
 */
@RestController
@RequestMapping("/api/conquistas")
public class ConquistaController {

    public record Avisadas(List<String> ids) {
    }

    private final ConquistaService service;

    public ConquistaController(ConquistaService service) {
        this.service = service;
    }

    @GetMapping
    public ConquistasResposta listar() {
        return service.listar();
    }

    @GetMapping("/novas")
    public List<ConquistasResposta.Aviso> novas() {
        return service.novas();
    }

    @PostMapping("/avisadas")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void avisadas(@RequestBody Avisadas dados) {
        if (dados.ids() == null) {
            throw new DadoInvalidoException("Informe as conquistas avisadas.");
        }
        service.marcarAvisadas(dados.ids());
    }
}
