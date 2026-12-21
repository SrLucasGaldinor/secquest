package com.secquest.regras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LojaTest {

    private final Catalogo.Bonus dobro1h = Catalogo.bonus("x2-1").orElseThrow();
    private final Catalogo.Bonus triplo1h = Catalogo.bonus("x3-1").orElseThrow();

    @Test
    void filaEConsumidaNaOrdemDaCompra() {
        var consumo = Loja.aplicar(
                List.of(new Loja.Compra(1, dobro1h, 0), new Loja.Compra(2, triplo1h, 0)), 90);
        assertEquals(60 + 30 * 2, consumo.bonusXp());
        assertEquals(Map.of(1L, 60, 2L, 30), consumo.usado());
    }

    @Test
    void compraQueAcabaNoMeioDaSessaoSoRendeOQueSobrou() {
        var consumo = Loja.aplicar(List.of(new Loja.Compra(1, dobro1h, 50)), 45);
        assertEquals(10, consumo.bonusXp());
        assertEquals(Map.of(1L, 60), consumo.usado());
    }

    @Test
    void semFilaNaoHaBonus() {
        assertEquals(0, Loja.aplicar(List.of(), 45).bonusXp());
    }

    @Test
    void recusasNaOrdemOfensivaSemanaSaldo() {
        assertTrue(Loja.recusaDoBonus(dobro1h, 14, 9, 0).orElseThrow().contains("15 dias"));
        assertTrue(Loja.recusaDoBonus(dobro1h, 15, 3, 0).orElseThrow().contains("limite"));
        assertTrue(Loja.recusaDoBonus(dobro1h, 15, 2, 11).orElseThrow().contains("faltam 1"));
        assertTrue(Loja.recusaDoBonus(dobro1h, 15, 2, 12).isEmpty());
        assertEquals(3, Loja.limiteDaSemana(89));
        assertEquals(5, Loja.limiteDaSemana(90));
        assertTrue(Loja.recusaDoBonus(dobro1h, 90, 4, 12).isEmpty());
    }
}
