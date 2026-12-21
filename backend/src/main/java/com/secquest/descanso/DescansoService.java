package com.secquest.descanso;

import com.secquest.conquista.ConquistaService;
import com.secquest.jogo.TravaDoJogo;
import com.secquest.registro.RegistroRepository;
import com.secquest.regras.BloqueioSemanal;
import com.secquest.regras.ConflitoRegraException;
import com.secquest.regras.Ofensiva;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DescansoService {

    private final DescansoRepository descansos;
    private final RegistroRepository registros;
    private final Clock clock;

    private final ConquistaService conquistas;
    private final TravaDoJogo trava;

    public DescansoService(DescansoRepository descansos, RegistroRepository registros,
            ConquistaService conquistas, TravaDoJogo trava, Clock clock) {
        this.conquistas = conquistas;
        this.trava = trava;
        this.descansos = descansos;
        this.registros = registros;
        this.clock = clock;
    }

    /** Usa o bloqueio semanal no dia de hoje. */
    @Transactional
    public LocalDate usarBloqueio() {
        trava.travar();
        LocalDate hoje = LocalDate.now(clock);
        Set<LocalDate> datasDeDescanso = descansos.datas();
        Ofensiva.Resultado ofensiva = Ofensiva.calcular(registros.datasComRegistro(), datasDeDescanso, hoje);

        BloqueioSemanal.motivoDaRecusa(ofensiva, datasDeDescanso, hoje).ifPresent(motivo -> {
            throw new ConflitoRegraException(motivo);
        });
        descansos.save(new Descanso(hoje, clock.instant()));
        conquistas.sincronizar();
        return hoje;
    }

    @Transactional(readOnly = true)
    public List<LocalDate> doMes(YearMonth mes) {
        return descansos.datasDoPeriodo(mes.atDay(1), mes.atEndOfMonth());
    }
}
