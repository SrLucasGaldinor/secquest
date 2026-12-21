package com.secquest.loja;

import java.util.List;

/**
 * Catálogo da Loja com o estado atual. A tela só decide o texto do botão com estes números;
 * o servidor repete as mesmas condições na compra.
 */
public record LojaResposta(long saldo, int ofensiva, long comprasNaSemana, int limiteDaSemana, int limiteNormal,
        int limiteAlto, int ofensivaDoLimiteAlto, BadgeEquipado equipado, List<Grupo> grupos, List<Bonus> bonus,
        List<NaFila> fila) {

    public record BadgeEquipado(String id, String nome) {
    }

    public record Badge(String id, String nome, int preco, boolean adquirido, boolean equipado) {
    }

    public record Grupo(String id, String nome, List<Badge> badges) {
    }

    public record Bonus(String id, String nome, int multiplicador, int horas, int preco, int ofensivaMinima) {
    }

    public record NaFila(long id, String nome, int restanteMinutos, int totalMinutos) {
    }
}
