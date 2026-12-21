package com.secquest.regras;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Fila de bônus de XP, limite semanal e condições de compra. */
public final class Loja {

    /** Uma compra de bônus ainda com tempo sobrando. */
    public record Compra(long id, Catalogo.Bonus bonus, int usadoMinutos) {
        public int restante() {
            return Math.max(0, bonus.minutos() - usadoMinutos);
        }
    }

    /** XP extra da sessão e o novo tempo usado das compras que foram consumidas. */
    public record Consumo(int bonusXp, Map<Long, Integer> usado) {
    }

    private Loja() {
    }

    /** applyBoosts: consome a fila na ordem da compra, sem alterar nada. */
    public static Consumo aplicar(List<Compra> naOrdemDaCompra, int minutos) {
        int falta = minutos;
        int bonus = 0;
        Map<Long, Integer> usado = new LinkedHashMap<>();
        for (Compra compra : naOrdemDaCompra) {
            if (falta <= 0 || compra.restante() <= 0) {
                continue;
            }
            int pega = Math.min(compra.restante(), falta);
            falta -= pega;
            bonus += pega * (compra.bonus().multiplicador() - 1);
            usado.put(compra.id(), compra.usadoMinutos() + pega);
        }
        return new Consumo(bonus, usado);
    }

    public static int limiteDaSemana(int ofensiva) {
        return ofensiva >= Catalogo.OFENSIVA_DO_LIMITE_ALTO
                ? Catalogo.LIMITE_SEMANAL_ALTO
                : Catalogo.LIMITE_SEMANAL;
    }

    /** Por que o bônus não pode ser comprado agora, na ordem do protótipo: ofensiva, semana, saldo. */
    public static Optional<String> recusaDoBonus(Catalogo.Bonus bonus, int ofensiva, long comprasNaSemana,
            long saldo) {
        if (ofensiva < bonus.ofensivaMinima()) {
            return Optional.of("Este bônus exige " + bonus.ofensivaMinima() + " dias de ofensiva.");
        }
        if (comprasNaSemana >= limiteDaSemana(ofensiva)) {
            return Optional.of("Você já atingiu o limite de compras desta semana.");
        }
        return recusaPorSaldo(bonus.preco(), saldo);
    }

    public static Optional<String> recusaPorSaldo(int preco, long saldo) {
        return saldo >= preco
                ? Optional.empty()
                : Optional.of("Saldo insuficiente: faltam " + (preco - saldo) + " circuitos.");
    }
}
