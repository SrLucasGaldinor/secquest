package com.secquest.resumo;

import com.secquest.descanso.DescansoRepository;
import com.secquest.registro.RegistroRepository;
import com.secquest.regras.BloqueioSemanal;
import com.secquest.regras.Ofensiva;
import com.secquest.regras.Titulos;
import com.secquest.regras.Xp;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResumoService {

    private final RegistroRepository registros;
    private final DescansoRepository descansos;
    private final Clock clock;

    public ResumoService(RegistroRepository registros, DescansoRepository descansos, Clock clock) {
        this.registros = registros;
        this.descansos = descansos;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public ResumoResposta resumo() {
        LocalDate hoje = LocalDate.now(clock);
        Set<LocalDate> datasDeDescanso = descansos.datas();
        Ofensiva.Resultado ofensiva = Ofensiva.calcular(registros.datasComRegistro(), datasDeDescanso, hoje);
        Xp.Progresso xp = Xp.calcular(registros.somarMinutos());

        return new ResumoResposta(hoje, xp.xpTotal(), xp.nivel(), xp.xpNoNivel(), xp.xpDoNivel(),
                Titulos.doNivel(xp.nivel()),
                new ResumoResposta.OfensivaResposta(ofensiva.atual(), ofensiva.melhor(),
                        ofensiva.registrouHoje(), ofensiva.descansoHoje(),
                        BloqueioSemanal.disponivel(datasDeDescanso, hoje),
                        BloqueioSemanal.motivoDaRecusa(ofensiva, datasDeDescanso, hoje).isEmpty()));
    }
}
