package com.secquest.regras;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class XpTest {

    @ParameterizedTest(name = "{0} XP = nível {1}")
    @CsvSource({
            "0,    1, 0,    720",
            "719,  1, 719,  720",
            "720,  2, 0,    2160",
            "2879, 2, 2159, 2160",
            "2880, 3, 0,    3600",
    })
    void nivelEProgresso(long total, int nivel, long noNivel, long doNivel) {
        assertEquals(new Xp.Progresso(total, nivel, noNivel, doNivel), Xp.calcular(total));
    }

    @Test
    void naoHaTetoDeNivel() {
        assertEquals(101, Xp.calcular(720L * 100 * 100).nivel());
    }

    @Test
    void titulos() {
        assertEquals(20, Titulos.TODOS.size());
        assertEquals(new Titulos.Rank(0, "NOOB"), Titulos.doNivel(1));
        assertEquals(new Titulos.Rank(19, "Lenda"), Titulos.doNivel(20));
        assertEquals(new Titulos.Rank(19, "Lenda"), Titulos.doNivel(25));
    }

    @Test
    void umMinutoValeUmXpEOServidorInformaIssoATela() {
        assertEquals(1, Xp.XP_POR_MINUTO);
        assertEquals(0, Xp.deMinutos(0));
        assertEquals(725, Xp.deMinutos(725));
    }
}