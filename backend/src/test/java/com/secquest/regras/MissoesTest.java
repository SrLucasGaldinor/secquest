package com.secquest.regras;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

class MissoesTest {

    /** Todos os dias de 2026 a 2029: metas e circuitos exatos, dificuldade com tolerância de 1e-12. */
    @Test
    void bateComOs1461DiasDoPrototipo() {
        JsonNode dias = Vetores.ler("missoes-2026-2029.json").get("dias");
        int conferidos = 0;
        for (var entrada : dias.properties()) {
            String data = entrada.getKey();
            JsonNode esperado = entrada.getValue();
            Missoes.DoDia m = Missoes.doDia(LocalDate.parse(data));
            assertEquals(esperado.get("estudo").asInt(), m.estudo().meta(), data);
            assertEquals(esperado.get("leitura").get("tipo").asString().equals("pgs")
                    ? Missoes.Tipo.PAGINAS : Missoes.Tipo.MINUTOS, m.leitura().tipo(), data);
            assertEquals(esperado.get("leitura").get("meta").asInt(), m.leitura().meta(), data);
            assertEquals(esperado.get("projeto").asInt(), m.projeto().meta(), data);
            assertEquals(esperado.get("dificuldade").asDouble(), m.dificuldade(), 1e-12, data);
            assertEquals(esperado.get("circuitos").asInt(), m.circuitos(), data);
            conferidos++;
        }
        assertEquals(1461, conferidos);
    }
}
