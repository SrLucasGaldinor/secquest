package com.secquest.resumo;

import com.secquest.descanso.DescansoRepository;
import com.secquest.registro.RegistroRepository;
import com.secquest.regras.BloqueioSemanal;
import com.secquest.regras.Categoria;
import com.secquest.regras.Ofensiva;
import com.secquest.regras.Semana;
import com.secquest.regras.Titulos;
import com.secquest.regras.Xp;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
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
        Instant fimDoDia = hoje.plusDays(1).atStartOfDay(clock.getZone()).toInstant();
        Set<LocalDate> datasDeRegistro = registros.datasComRegistro();
        Set<LocalDate> datasDeDescanso = descansos.datas();
        Ofensiva.Resultado ofensiva = Ofensiva.calcular(datasDeRegistro, datasDeDescanso, hoje);

        // Somas e contagens são feitas no banco, não em memória.
        long minutosTotal = registros.somarMinutos();
        Xp.Progresso xp = Xp.calcular(Xp.deMinutos(minutosTotal));
        LocalDate segunda = Semana.segunda(hoje);
        long minutosDaSemana = registros.somarMinutosEntre(segunda, segunda.plusDays(6));
        Map<Categoria, Long> porCategoria = registros.somarMinutosPorCategoria().stream()
                .collect(Collectors.toMap(m -> m.getCategoria(), m -> m.getMinutos()));
        LocalDate primeiroDia = Stream.of(registros.primeiraData(), descansos.primeiraData())
                .filter(d -> d != null)
                .min(Comparator.naturalOrder())
                .orElse(null);

        return new ResumoResposta(hoje, fimDoDia, Xp.XP_POR_MINUTO, registros.somarMinutosEntre(hoje, hoje), xp.xpTotal(), xp.nivel(), xp.xpNoNivel(),
                xp.xpDoNivel(), Titulos.doNivel(xp.nivel()),
                new ResumoResposta.OfensivaResposta(ofensiva.atual(), ofensiva.melhor(),
                        ofensiva.registrouHoje(), ofensiva.descansoHoje(),
                        BloqueioSemanal.disponivel(datasDeDescanso, hoje),
                        BloqueioSemanal.motivoDaRecusa(ofensiva, datasDeDescanso, hoje).isEmpty()),
                new ResumoResposta.SemanaResposta(Semana.dias(hoje, datasDeRegistro, datasDeDescanso),
                        minutosDaSemana),
                new ResumoResposta.TotaisResposta(minutosTotal,
                        porCategoria.getOrDefault(Categoria.ESTUDO, 0L),
                        porCategoria.getOrDefault(Categoria.LEITURA, 0L),
                        porCategoria.getOrDefault(Categoria.PROJETO, 0L),
                        registros.contarDiasComRegistro(), primeiroDia));
    }
}
