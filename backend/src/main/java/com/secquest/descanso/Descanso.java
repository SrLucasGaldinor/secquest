package com.secquest.descanso;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "descanso")
public class Descanso {

    @Id
    private LocalDate data;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected Descanso() {
    }

    public Descanso(LocalDate data, Instant criadoEm) {
        this.data = data;
        this.criadoEm = criadoEm;
    }

    public LocalDate getData() {
        return data;
    }
}
