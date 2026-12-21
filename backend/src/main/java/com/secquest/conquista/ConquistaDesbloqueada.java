package com.secquest.conquista;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "conquista")
public class ConquistaDesbloqueada {

    @Id
    @Column(length = 30)
    private String id;

    @Column(name = "desbloqueada_em", nullable = false)
    private LocalDate desbloqueadaEm;

    @Column(nullable = false)
    private boolean avisada;

    protected ConquistaDesbloqueada() {
    }

    public ConquistaDesbloqueada(String id, LocalDate desbloqueadaEm, boolean avisada) {
        this.id = id;
        this.desbloqueadaEm = desbloqueadaEm;
        this.avisada = avisada;
    }

    public void marcarAvisada() {
        this.avisada = true;
    }

    public String getId() {
        return id;
    }

    public LocalDate getDesbloqueadaEm() {
        return desbloqueadaEm;
    }

    public boolean isAvisada() {
        return avisada;
    }
}
