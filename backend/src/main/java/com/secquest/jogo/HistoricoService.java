package com.secquest.jogo;

import com.secquest.atividade.Atividade;
import com.secquest.atividade.AtividadeRepository;
import com.secquest.descanso.DescansoRepository;
import com.secquest.loja.BadgeComprado;
import com.secquest.loja.BadgeCompradoRepository;
import com.secquest.registro.RegistroRepository;
import com.secquest.regras.Categoria;
import com.secquest.regras.Conquistas;
import com.secquest.regras.DiaPerfeito;
import com.secquest.regras.Missoes;
import com.secquest.regras.Sessao;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/** Lê do banco o que as regras puras precisam e credita os dias perfeitos. */
@Service
public class HistoricoService {

    private final RegistroRepository registros;
    private final DescansoRepository descansos;
    private final AtividadeRepository atividades;
    private final BadgeCompradoRepository badges;
    private final DiaGanhoRepository diasGanhos;
    private final Clock clock;

    public HistoricoService(RegistroRepository registros, DescansoRepository descansos,
            AtividadeRepository atividades, BadgeCompradoRepository badges, DiaGanhoRepository diasGanhos,
            Clock clock) {
        this.registros = registros;
        this.descansos = descansos;
        this.atividades = atividades;
        this.badges = badges;
        this.diasGanhos = diasGanhos;
        this.clock = clock;
    }

    public Conquistas.Historico atual() {
        Map<Categoria, Long> concluidas = atividades.findByConcluidaTrue().stream()
                .collect(Collectors.groupingBy(Atividade::getCategoria, Collectors.counting()));
        return new Conquistas.Historico(registros.sessoes(), descansos.datas(),
                badges.findAll().stream().map(BadgeComprado::getBadgeId).collect(Collectors.toSet()), concluidas);
    }

    public List<Sessao> doDia(LocalDate data) {
        return registros.sessoesDoDia(data);
    }

    /**
     * Credita o dia se ele fechou as 3 missões e ainda não foi creditado. Só acrescenta: nunca remove.
     * Devolve os circuitos ganhos agora (0 se nada mudou).
     */
    public int creditarDia(LocalDate data) {
        if (diasGanhos.existsById(data)) {
            return 0;
        }
        Missoes.DoDia missoes = Missoes.doDia(data);
        if (!DiaPerfeito.perfeito(doDia(data), missoes)) {
            return 0;
        }
        diasGanhos.save(new DiaGanho(data, missoes.circuitos(), clock.instant()));
        return missoes.circuitos();
    }
}
