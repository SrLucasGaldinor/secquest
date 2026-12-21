package com.secquest.atividade;

import com.secquest.conquista.ConquistaService;
import com.secquest.jogo.TravaDoJogo;
import com.secquest.registro.RegistroRepository;
import com.secquest.registro.RegistroRepository.ResumoDaAtividade;
import com.secquest.regras.Categoria;
import com.secquest.regras.ConflitoRegraException;
import com.secquest.regras.NaoEncontradoException;
import com.secquest.regras.RegrasDeAtividade;
import com.secquest.regras.Textos;
import com.secquest.regras.Unidade;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AtividadeService {

    private static final String NOME_REPETIDO =
            "Já existe uma atividade em andamento com esse nome nesta categoria.";

    private final AtividadeRepository atividades;
    private final RegistroRepository registros;
    private final Clock clock;

    private final ConquistaService conquistas;
    private final TravaDoJogo trava;

    public AtividadeService(AtividadeRepository atividades, RegistroRepository registros,
            ConquistaService conquistas, TravaDoJogo trava, Clock clock) {
        this.conquistas = conquistas;
        this.trava = trava;
        this.atividades = atividades;
        this.registros = registros;
        this.clock = clock;
    }

    @Transactional
    public AtividadeResposta criar(Categoria categoria, String nome, Unidade unidade, Integer total,
            BigDecimal estimativaHoras) {
        RegrasDeAtividade.Nova nova = RegrasDeAtividade.nova(categoria, nome, unidade, total, estimativaHoras);
        // Rede de segurança: a tela já seleciona a atividade existente, mas dois aparelhos podem se cruzar.
        if (atividades.existsByCategoriaAndConcluidaFalseAndNomeIgnoreCase(nova.categoria(), nova.nome())) {
            throw new ConflitoRegraException(NOME_REPETIDO);
        }
        return AtividadeResposta.semSessoes(atividades.save(new Atividade(nova, clock.instant())));
    }

    @Transactional(readOnly = true)
    public List<AtividadeResposta> listar(Categoria categoria, Boolean concluida) {
        Map<Long, ResumoDaAtividade> resumos = registros.resumirPorAtividade().stream()
                .collect(Collectors.toMap(ResumoDaAtividade::getAtividadeId, Function.identity()));
        return atividades.filtrar(categoria, concluida).stream()
                .map(a -> resposta(a, resumos.get(a.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public DetalheDaAtividade detalhar(Long id) {
        Atividade atividade = atividades.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Atividade não encontrada."));
        List<DetalheDaAtividade.Sessao> sessoes = registros.findTop6ByAtividade_IdOrderByDataDescIdDesc(id).stream()
                .map(r -> new DetalheDaAtividade.Sessao(r.getId(), r.getData(), r.getMinutos(), r.getUnidades(),
                        r.getPaginas(), r.getNota()))
                .toList();
        return new DetalheDaAtividade(resposta(atividade, registros.resumirDaAtividade(id).orElse(null)), sessoes);
    }

    /** Campo ausente não muda. concluida vale só para Projeto (concluir e reabrir pelo modal). */
    @Transactional
    public AtividadeResposta editar(Long id, String nome, Integer total, Boolean concluida) {
        trava.travar();
        Atividade atividade = atividades.buscarParaAtualizar(id)
                .orElseThrow(() -> new NaoEncontradoException("Atividade não encontrada."));
        if (nome != null) {
            String novoNome = Textos.nome(nome);
            if (!atividade.isConcluida()) {
                garantirNomeLivre(atividade.getCategoria(), novoNome, id);
            }
            atividade.renomear(novoNome);
        }
        if (total != null) {
            int novo = RegrasDeAtividade.novoTotal(atividade.getCategoria(), total, atividade.getFeito());
            atividade.mudarTotal(novo, clock.instant());
        }
        if (concluida != null) {
            RegrasDeAtividade.validarConclusaoManual(atividade.getCategoria());
            if (!concluida && atividade.isConcluida()) {
                garantirNomeLivre(atividade.getCategoria(), atividade.getNome(), id);
            }
            atividade.definirConclusao(concluida, clock.instant());
        }
        // Concluir, reabrir ou mudar o total pode mudar uma métrica.
        conquistas.sincronizar();
        return resposta(atividade, registros.resumirDaAtividade(id).orElse(null));
    }

    private void garantirNomeLivre(Categoria categoria, String nome, Long idIgnorado) {
        if (atividades.existsByCategoriaAndConcluidaFalseAndNomeIgnoreCaseAndIdNot(categoria, nome, idIgnorado)) {
            throw new ConflitoRegraException(NOME_REPETIDO);
        }
    }

    private static AtividadeResposta resposta(Atividade a, ResumoDaAtividade resumo) {
        return resumo == null
                ? AtividadeResposta.semSessoes(a)
                : AtividadeResposta.de(a, resumo.getMinutos(), resumo.getSessoes(), resumo.getUltimaSessao());
    }
}
