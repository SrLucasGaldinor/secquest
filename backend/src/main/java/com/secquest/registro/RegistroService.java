package com.secquest.registro;

import com.secquest.conquista.ConquistaService;
import com.secquest.jogo.HistoricoService;
import com.secquest.jogo.TravaDoJogo;
import com.secquest.loja.LojaService;
import com.secquest.regras.Categoria;
import com.secquest.regras.DiaPerfeito;
import com.secquest.regras.Missoes;
import com.secquest.regras.Sessao;
import com.secquest.regras.Xp;
import java.util.ArrayList;
import java.util.Arrays;
import com.secquest.atividade.Atividade;
import com.secquest.atividade.AtividadeRepository;
import com.secquest.regras.DadoInvalidoException;
import com.secquest.regras.NaoEncontradoException;
import com.secquest.regras.RegrasDeRegistro;
import com.secquest.regras.Textos;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistroService {

    private final RegistroRepository registros;
    private final AtividadeRepository atividades;
    private final HistoricoService historico;
    private final LojaService loja;
    private final ConquistaService conquistas;
    private final TravaDoJogo trava;
    private final Clock clock;

    public RegistroService(RegistroRepository registros, AtividadeRepository atividades, HistoricoService historico,
            LojaService loja, ConquistaService conquistas, TravaDoJogo trava, Clock clock) {
        this.historico = historico;
        this.loja = loja;
        this.conquistas = conquistas;
        this.trava = trava;
        this.registros = registros;
        this.atividades = atividades;
        this.clock = clock;
    }

    /** Grava a sessão e o progresso da atividade na mesma transação. */
    @Transactional
    public RegistroResposta registrar(Long atividadeId, Integer minutos, String nota,
            RegrasDeRegistro.Informado informado) {
        if (atividadeId == null) {
            throw new DadoInvalidoException("Informe a atividade.");
        }
        int minutosValidos = RegrasDeRegistro.minutos(minutos);
        String notaValida = Textos.nota(nota);
        trava.travar();
        Atividade atividade = atividades.buscarParaAtualizar(atividadeId)
                .orElseThrow(() -> new NaoEncontradoException("Atividade não encontrada."));

        RegrasDeRegistro.Resultado resultado = RegrasDeRegistro.aplicar(
                new RegrasDeRegistro.Situacao(atividade.getCategoria(), atividade.getTotal(),
                        atividade.getFeito(), atividade.isConcluida()),
                informado);

        Instant agora = clock.instant();
        atividade.aplicarProgresso(resultado.feito(), resultado.concluida(), agora);
        LocalDate hoje = LocalDate.now(clock);
        List<Sessao> antes = historico.doDia(hoje);
        Registro novo = new Registro(atividade, hoje, minutosValidos, resultado.paginas(), resultado.unidades(),
                notaValida, agora);
        novo.receberBonus(loja.consumir(minutosValidos));
        Registro registro = registros.save(novo);
        List<Categoria> cumpridas = missoesCumpridas(antes, historico.doDia(hoje), Missoes.doDia(hoje));
        int circuitos = historico.creditarDia(hoje);
        conquistas.sincronizar();
        return RegistroResposta.de(registro, cumpridas, circuitos);
    }

    /** As missões que não estavam cumpridas e passaram a estar, na ordem Estudo, Leitura, Projeto. */
    private static List<Categoria> missoesCumpridas(List<Sessao> antes, List<Sessao> depois, Missoes.DoDia missoes) {
        return Arrays.stream(Categoria.values())
                .filter(c -> !DiaPerfeito.cumprida(antes, missoes, c) && DiaPerfeito.cumprida(depois, missoes, c))
                .toList();
    }

    /** A prévia que a tela mostra antes de salvar: XP, bônus da Loja e circuitos que a sessão faria ganhar. */
    @Transactional(readOnly = true)
    public PreviaResposta previa(Categoria categoria, Integer minutos, Integer paginas) {
        int minutosValidos = RegrasDeRegistro.minutos(minutos);
        if (categoria == null) {
            throw new DadoInvalidoException("Informe a categoria.");
        }
        int paginasValidas = paginas == null || categoria != Categoria.LEITURA ? 0 : Math.max(0, paginas);
        LocalDate hoje = LocalDate.now(clock);
        Missoes.DoDia missoes = Missoes.doDia(hoje);
        List<Sessao> antes = historico.doDia(hoje);
        List<Sessao> depois = new ArrayList<>(antes);
        depois.add(new Sessao(hoje, categoria, minutosValidos, paginasValidas, 0));
        int circuitos = !DiaPerfeito.perfeito(antes, missoes) && DiaPerfeito.perfeito(depois, missoes)
                ? missoes.circuitos() : 0;
        int bonus = loja.bonusPrevisto(minutosValidos);
        return new PreviaResposta((int) Xp.deMinutos(minutosValidos) + bonus, bonus, circuitos);
    }

    @Transactional(readOnly = true)
    public List<RegistroResposta> listar(YearMonth mes, LocalDate dia) {
        if ((mes == null) == (dia == null)) {
            throw new DadoInvalidoException("Informe o mês (mes=AAAA-MM) ou o dia (dia=AAAA-MM-DD).");
        }
        LocalDate inicio = dia != null ? dia : mes.atDay(1);
        LocalDate fim = dia != null ? dia : mes.atEndOfMonth();
        return registros.doPeriodo(inicio, fim).stream().map(RegistroResposta::de).toList();
    }

    /** Edita somente minutos e nota. Campo ausente não muda; nota vazia apaga a nota. */
    @Transactional
    public RegistroResposta editar(Long id, Integer minutos, String nota) {
        trava.travar();
        Registro registro = registros.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Registro não encontrado."));
        if (minutos != null) {
            registro.mudarMinutos(RegrasDeRegistro.minutos(minutos));
        }
        if (nota != null) {
            registro.mudarNota(Textos.nota(nota));
        }
        if (minutos != null) {
            // Só acrescenta: editar para baixo não desfaz o dia perfeito. O bônus gravado não muda.
            historico.creditarDia(registro.getData());
            conquistas.sincronizar();
        }
        return RegistroResposta.de(registro);
    }
}
