package com.secquest.registro;

import com.secquest.atividade.Atividade;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "registro")
public class Registro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "atividade_id", nullable = false)
    private Atividade atividade;

    @Column(nullable = false)
    private LocalDate data;

    @Column(nullable = false)
    private int minutos;

    @Column(nullable = false)
    private int paginas;

    @Column(nullable = false)
    private int unidades;

    @Column(length = 200)
    private String nota;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    /** XP extra da Loja, gravado no registro e nunca recalculado. */
    @Column(name = "bonus_xp", nullable = false)
    private int bonusXp;

    protected Registro() {
    }

    public Registro(Atividade atividade, LocalDate data, int minutos, int paginas, int unidades, String nota,
            Instant criadoEm) {
        this.atividade = atividade;
        this.data = data;
        this.minutos = minutos;
        this.paginas = paginas;
        this.unidades = unidades;
        this.nota = nota;
        this.criadoEm = criadoEm;
    }

    public void receberBonus(int xp) {
        this.bonusXp = xp;
    }

    public void mudarMinutos(int novosMinutos) {
        this.minutos = novosMinutos;
    }

    public void mudarNota(String novaNota) {
        this.nota = novaNota;
    }

    public Long getId() {
        return id;
    }

    public Atividade getAtividade() {
        return atividade;
    }

    public LocalDate getData() {
        return data;
    }

    public int getMinutos() {
        return minutos;
    }

    public int getBonusXp() {
        return bonusXp;
    }

    public int getPaginas() {
        return paginas;
    }

    public int getUnidades() {
        return unidades;
    }

    public String getNota() {
        return nota;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
