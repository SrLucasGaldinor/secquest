package com.secquest.loja;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "compra_bonus")
public class CompraBonus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bonus_id", nullable = false, length = 20)
    private String bonusId;

    @Column(nullable = false)
    private int preco;

    @Column(name = "comprado_em", nullable = false)
    private LocalDate compradoEm;

    @Column(name = "usado_minutos", nullable = false)
    private int usadoMinutos;

    protected CompraBonus() {
    }

    public CompraBonus(String bonusId, int preco, LocalDate compradoEm) {
        this.bonusId = bonusId;
        this.preco = preco;
        this.compradoEm = compradoEm;
    }

    public void usar(int total) {
        this.usadoMinutos = total;
    }

    public Long getId() {
        return id;
    }

    public String getBonusId() {
        return bonusId;
    }

    public int getUsadoMinutos() {
        return usadoMinutos;
    }
}
