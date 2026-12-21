package com.secquest.conquista;

import com.secquest.atividade.Atividade;
import com.secquest.atividade.AtividadeRepository;
import com.secquest.jogo.HistoricoService;
import com.secquest.jogo.TravaDoJogo;
import com.secquest.regras.Categoria;
import com.secquest.regras.Conquistas;
import com.secquest.regras.Sessao;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Passo único da Etapa 04: credita os dias perfeitos do histórico que já existia e reexecuta o histórico dia a
 * dia para gravar as conquistas com a data em que foram alcançadas, todas já avisadas (sem enxurrada de avisos).
 * Fica marcado em app_meta, na mesma transação: ou roda inteiro, ou não roda.
 */
@Component
public class Retroativo implements ApplicationRunner {

    public static final String MARCA = "retroativo_etapa04";

    private static final Logger LOG = LoggerFactory.getLogger(Retroativo.class);

    private final ConquistaService conquistas;
    private final HistoricoService historico;
    private final AtividadeRepository atividades;
    private final TravaDoJogo trava;
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transacao;
    private final Clock clock;

    public Retroativo(ConquistaService conquistas, HistoricoService historico, AtividadeRepository atividades,
            TravaDoJogo trava, JdbcTemplate jdbc, PlatformTransactionManager transacoes, Clock clock) {
        this.conquistas = conquistas;
        this.historico = historico;
        this.atividades = atividades;
        this.trava = trava;
        this.jdbc = jdbc;
        this.transacao = new TransactionTemplate(transacoes);
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        executar();
    }

    /** Devolve false se o passo já tinha rodado. */
    public boolean executar() {
        return Boolean.TRUE.equals(transacao.execute(status -> {
            trava.travar();
            Integer feito = jdbc.queryForObject("SELECT count(*) FROM app_meta WHERE chave = ?", Integer.class,
                    MARCA);
            if (feito != null && feito > 0) {
                return false;
            }
            reexecutar();
            jdbc.update("INSERT INTO app_meta (chave, valor) VALUES (?, ?)", MARCA, LocalDate.now(clock).toString());
            return true;
        }));
    }

    private void reexecutar() {
        Conquistas.Historico tudo = historico.atual();
        List<Atividade> concluidas = atividades.findByConcluidaTrue();
        TreeSet<LocalDate> datas = new TreeSet<>(tudo.descansos());
        tudo.sessoes().forEach(s -> datas.add(s.data()));
        concluidas.forEach(a -> datas.add(concluidaNoDia(a)));
        tudo.sessoes().stream().map(Sessao::data).distinct().sorted().forEach(historico::creditarDia);
        for (LocalDate data : datas) {
            List<Sessao> ate = tudo.sessoes().stream().filter(s -> !s.data().isAfter(data)).toList();
            Set<LocalDate> descansos = tudo.descansos().stream().filter(d -> !d.isAfter(data))
                    .collect(Collectors.toSet());
            Map<Categoria, Long> fins = concluidas.stream().filter(a -> !concluidaNoDia(a).isAfter(data))
                    .collect(Collectors.groupingBy(Atividade::getCategoria, Collectors.counting()));
            conquistas.desbloquear(Conquistas.metricas(
                    new Conquistas.Historico(ate, descansos, Set.of(), fins), data), data, true);
        }
        LOG.info("Etapa 04: histórico anterior processado ({} dias com eventos).", datas.size());
    }

    private LocalDate concluidaNoDia(Atividade atividade) {
        return atividade.getConcluidaEm() == null
                ? LocalDate.now(clock)
                : LocalDate.ofInstant(atividade.getConcluidaEm(), clock.getZone());
    }
}
