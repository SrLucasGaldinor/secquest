package com.secquest.jogo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

/** Um dia perfeito já creditado. */
@Entity
@Table(name = "dia_perfeito")
public class DiaGanho {

    @Id
    private LocalDate data;

    @Column(nullable = false)
    private int circuitos;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected DiaGanho() {
    }

    public DiaGanho(LocalDate data, int circuitos, Instant criadoEm) {
        this.data = data;
        this.circuitos = circuitos;
        this.criadoEm = criadoEm;
    }
}
