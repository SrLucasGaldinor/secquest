package com.secquest.loja;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "badge_comprado")
public class BadgeComprado {

    @Id
    @Column(name = "badge_id", length = 30)
    private String badgeId;

    @Column(nullable = false)
    private int preco;

    @Column(name = "comprado_em", nullable = false)
    private LocalDate compradoEm;

    @Column(nullable = false)
    private boolean equipado;

    protected BadgeComprado() {
    }

    public BadgeComprado(String badgeId, int preco, LocalDate compradoEm) {
        this.badgeId = badgeId;
        this.preco = preco;
        this.compradoEm = compradoEm;
    }

    public void equipar(boolean sim) {
        this.equipado = sim;
    }

    public String getBadgeId() {
        return badgeId;
    }

    public boolean isEquipado() {
        return equipado;
    }
}
