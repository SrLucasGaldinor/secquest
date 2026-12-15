package com.secquest.atividade;

import com.secquest.regras.Categoria;
import com.secquest.regras.RegrasDeAtividade;
import com.secquest.regras.Unidade;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "atividade")
public class Atividade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false)
    private Categoria categoria;

    @Column(nullable = false, length = 100)
    private String nome;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private Unidade unidade;

    private Integer total;

    @Column(nullable = false)
    private int feito;

    @Column(name = "estimativa_minutos")
    private Integer estimativaMinutos;

    @Column(nullable = false)
    private boolean concluida;

    @Column(name = "criada_em", nullable = false)
    private Instant criadaEm;

    @Column(name = "concluida_em")
    private Instant concluidaEm;

    protected Atividade() {
    }

    public Atividade(RegrasDeAtividade.Nova nova, Instant agora) {
        this.categoria = nova.categoria();
        this.nome = nova.nome();
        this.unidade = nova.unidade();
        this.total = nova.total();
        this.estimativaMinutos = nova.estimativaMinutos();
        this.criadaEm = agora;
    }

    public void renomear(String novoNome) {
        this.nome = novoNome;
    }

    /** Muda o total e recalcula a conclusão: conclui se não falta nada, reabre se voltou a faltar. */
    public void mudarTotal(int novoTotal, Instant agora) {
        this.total = novoTotal;
        marcarConclusao(feito == novoTotal, agora);
    }

    /** Concluir ou reabrir à mão (só Projeto; a regra está em RegrasDeAtividade). */
    public void definirConclusao(boolean concluida, Instant agora) {
        marcarConclusao(concluida, agora);
    }

    public void aplicarProgresso(int novoFeito, boolean concluiu, Instant agora) {
        this.feito = novoFeito;
        marcarConclusao(concluiu, agora);
    }

    private void marcarConclusao(boolean novaSituacao, Instant agora) {
        if (novaSituacao != concluida) {
            concluida = novaSituacao;
            concluidaEm = novaSituacao ? agora : null;
        }
    }

    public Long getId() {
        return id;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getNome() {
        return nome;
    }

    public Unidade getUnidade() {
        return unidade;
    }

    public Integer getTotal() {
        return total;
    }

    public int getFeito() {
        return feito;
    }

    public Integer getEstimativaMinutos() {
        return estimativaMinutos;
    }

    public boolean isConcluida() {
        return concluida;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }

    public Instant getConcluidaEm() {
        return concluidaEm;
    }
}
