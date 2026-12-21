package com.secquest.conquista;

import com.secquest.jogo.HistoricoService;
import com.secquest.regras.Catalogo;
import com.secquest.regras.Conquistas;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConquistaService {

    private final ConquistaRepository conquistas;
    private final HistoricoService historico;
    private final Clock clock;

    public ConquistaService(ConquistaRepository conquistas, HistoricoService historico, Clock clock) {
        this.conquistas = conquistas;
        this.historico = historico;
        this.clock = clock;
    }

    /** Roda no fim de toda operação que pode mudar uma métrica, dentro da transação já travada. */
    public void sincronizar() {
        LocalDate hoje = LocalDate.now(clock);
        desbloquear(Conquistas.metricas(historico.atual(), hoje), hoje, false);
    }

    /** Só acrescenta: conquista nunca é revogada. */
    void desbloquear(Map<String, Long> metricas, LocalDate data, boolean avisada) {
        Map<String, ConquistaDesbloqueada> tenho = porId();
        Conquistas.alcancadas(metricas).stream()
                .filter(id -> !tenho.containsKey(id))
                .forEach(id -> conquistas.save(new ConquistaDesbloqueada(id, data, avisada)));
    }

    @Transactional(readOnly = true)
    public ConquistasResposta listar() {
        Map<String, Long> metricas = Conquistas.metricas(historico.atual(), LocalDate.now(clock));
        Map<String, ConquistaDesbloqueada> tenho = porId();
        List<ConquistasResposta.Item> desbloqueadas = new ArrayList<>();
        List<ConquistasResposta.Item> bloqueadas = new ArrayList<>();
        for (Catalogo.Conquista c : Catalogo.CONQUISTAS) {
            ConquistaDesbloqueada minha = tenho.get(c.id());
            Conquistas.Progresso p = Conquistas.progresso(c, metricas);
            (minha == null ? bloqueadas : desbloqueadas).add(new ConquistasResposta.Item(c.id(), c.nome(),
                    c.descricao(), c.dificuldade(), c.meta(), c.unidade(), c.formato(), p.atual(), p.porcentagem(),
                    minha == null ? null : minha.getDesbloqueadaEm()));
        }
        // A ordenação é estável: no empate vale a ordem do catálogo.
        desbloqueadas.sort(Comparator.comparing(ConquistasResposta.Item::desbloqueadaEm,
                Comparator.reverseOrder()));
        bloqueadas.sort(Comparator.comparingInt(ConquistasResposta.Item::porcentagem).reversed());
        return new ConquistasResposta(Catalogo.CONQUISTAS.size(), desbloqueadas, bloqueadas);
    }

    @Transactional(readOnly = true)
    public List<ConquistasResposta.Aviso> novas() {
        Map<String, ConquistaDesbloqueada> tenho = porId();
        return Catalogo.CONQUISTAS.stream()
                .filter(c -> tenho.containsKey(c.id()) && !tenho.get(c.id()).isAvisada())
                .map(c -> new ConquistasResposta.Aviso(c.id(), c.nome(), c.descricao()))
                .toList();
    }

    @Transactional
    public void marcarAvisadas(List<String> ids) {
        conquistas.findAllById(ids).forEach(ConquistaDesbloqueada::marcarAvisada);
    }

    private Map<String, ConquistaDesbloqueada> porId() {
        return conquistas.findAll().stream()
                .collect(Collectors.toMap(ConquistaDesbloqueada::getId, Function.identity()));
    }
}
