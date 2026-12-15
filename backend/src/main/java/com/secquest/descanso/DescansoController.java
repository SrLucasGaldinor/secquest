package com.secquest.descanso;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/descansos")
public class DescansoController {

    public record DescansoResposta(LocalDate data) {
    }

    private final DescansoService service;

    public DescansoController(DescansoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DescansoResposta usarBloqueio() {
        return new DescansoResposta(service.usarBloqueio());
    }

    @GetMapping
    public List<LocalDate> doMes(@RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth mes) {
        return service.doMes(mes);
    }
}
