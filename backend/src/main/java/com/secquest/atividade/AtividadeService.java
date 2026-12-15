package com.secquest.atividade;

import com.secquest.registro.RegistroRepository;
import com.secquest.regras.Categoria;
import com.secquest.regras.NaoEncontradoException;
import com.secquest.regras.RegrasDeAtividade;
import com.secquest.regras.Textos;
import com.secquest.regras.Unidade;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AtividadeService {

    private final AtividadeRepository atividades;
    private final RegistroRepository registros;
    private final Clock clock;

    public AtividadeService(AtividadeRepository atividades, RegistroRepository registros, Clock clock) {
        this.atividades = atividades;
        this.registros = registros;
        this.clock = clock;
    }

    @Transactional
    public AtividadeResposta criar(Categoria categoria, String nome, Unidade unidade, Integer total,
            BigDecimal estimativaHoras) {
        RegrasDeAtividade.Nova nova = RegrasDeAtividade.nova(categoria, nome, unidade, total, estimativaHoras);
        return AtividadeResposta.de(atividades.save(new Atividade(nova, clock.instant())), 0);
    }

    @Transactional(readOnly = true)
    public List<AtividadeResposta> listar(Categoria categoria, Boolean concluida) {
        Map<Long, Long> minutos = registros.somarMinutosPorAtividade().stream()
                .collect(Collectors.toMap(
                        RegistroRepository.MinutosDaAtividade::getAtividadeId,
                        RegistroRepository.MinutosDaAtividade::getMinutos));
        return atividades.filtrar(categoria, concluida).stream()
                .map(a -> AtividadeResposta.de(a, minutos.getOrDefault(a.getId(), 0L)))
                .toList();
    }

    @Transactional
    public AtividadeResposta editar(Long id, String nome, Integer total) {
        Atividade atividade = atividades.buscarParaAtualizar(id)
                .orElseThrow(() -> new NaoEncontradoException("Atividade não encontrada."));
        if (nome != null) {
            atividade.renomear(Textos.nome(nome));
        }
        if (total != null) {
            int novo = RegrasDeAtividade.novoTotal(atividade.getCategoria(), total, atividade.getFeito());
            atividade.mudarTotal(novo, clock.instant());
        }
        return AtividadeResposta.de(atividade, registros.somarMinutosDaAtividade(id));
    }
}
