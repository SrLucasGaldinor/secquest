package com.secquest.registro;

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
    private final Clock clock;

    public RegistroService(RegistroRepository registros, AtividadeRepository atividades, Clock clock) {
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
        Atividade atividade = atividades.buscarParaAtualizar(atividadeId)
                .orElseThrow(() -> new NaoEncontradoException("Atividade não encontrada."));

        RegrasDeRegistro.Resultado resultado = RegrasDeRegistro.aplicar(
                new RegrasDeRegistro.Situacao(atividade.getCategoria(), atividade.getTotal(),
                        atividade.getFeito(), atividade.isConcluida()),
                informado);

        Instant agora = clock.instant();
        atividade.aplicarProgresso(resultado.feito(), resultado.concluida(), agora);
        Registro registro = registros.save(new Registro(atividade, LocalDate.now(clock), minutosValidos,
                resultado.paginas(), resultado.unidades(), notaValida, agora));
        return RegistroResposta.de(registro);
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
        Registro registro = registros.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Registro não encontrado."));
        if (minutos != null) {
            registro.mudarMinutos(RegrasDeRegistro.minutos(minutos));
        }
        if (nota != null) {
            registro.mudarNota(Textos.nota(nota));
        }
        return RegistroResposta.de(registro);
    }
}
