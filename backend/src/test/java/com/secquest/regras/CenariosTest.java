package com.secquest.regras;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import tools.jackson.databind.JsonNode;

/** 18 históricos sintéticos: o Java tem de calcular tudo o que o protótipo calculou. */
class CenariosTest {

    @TestFactory
    Stream<DynamicTest> cenariosDoPrototipo() {
        JsonNode cenarios = Vetores.ler("regras-cenarios.json").get("cenarios");
        assertEquals(18, cenarios.size());
        return cenarios.valueStream()
                .map(c -> DynamicTest.dynamicTest(c.get("nome").asString(), () -> conferir(c)));
    }

    private static void conferir(JsonNode c) {
        LocalDate hoje = LocalDate.parse(c.get("hoje").asString());
        List<Sessao> sessoes = new ArrayList<>();
        c.get("sessoes").forEach(s -> sessoes.add(new Sessao(LocalDate.parse(s.get("data").asString()),
                Categoria.valueOf(s.get("categoria").asString().toUpperCase()), s.get("minutos").asInt(),
                s.get("paginas").asInt(), s.get("bonus").asInt())));
        Set<LocalDate> descansos = new HashSet<>();
        c.get("descansos").forEach(d -> descansos.add(LocalDate.parse(d.asString())));
        Set<String> badges = new HashSet<>();
        c.get("badges").forEach(b -> badges.add(b.asString()));
        Map<Categoria, Long> concluidas = new LinkedHashMap<>();
        c.get("concluidas").properties().forEach(e -> concluidas.put(
                Categoria.valueOf(e.getKey().toUpperCase()), (long) e.getValue().asInt()));
        JsonNode esperado = c.get("esperado");

        Map<String, Long> metricas = Conquistas.metricas(
                new Conquistas.Historico(sessoes, descansos, badges, concluidas), hoje);
        Map<String, Long> esperadas = new LinkedHashMap<>();
        esperado.get("metricas").properties().forEach(e -> esperadas.put(e.getKey(), e.getValue().asLong()));
        assertEquals(esperadas, metricas);

        JsonNode xp = esperado.get("xp");
        long total = sessoes.stream().mapToLong(s -> Xp.deMinutos(s.minutos()) + s.bonus()).sum();
        Xp.Progresso p = Xp.calcular(total);
        assertEquals(xp.get("total").asLong(), p.xpTotal());
        assertEquals(xp.get("nivel").asInt(), p.nivel());
        assertEquals(xp.get("noNivel").asLong(), p.xpNoNivel());
        assertEquals(xp.get("doNivel").asLong(), p.xpDoNivel());
        SortedSet<LocalDate> perfeitos = DiaPerfeito.datas(sessoes);
        assertEquals(xp.get("diasPerfeitos").asInt(), perfeitos.size());
        assertEquals(xp.get("maiorSequenciaDePerfeitos").asInt(), DiaPerfeito.maiorSequencia(perfeitos));
        assertEquals(xp.get("circuitosGanhos").asInt(), DiaPerfeito.circuitosGanhos(perfeitos));

        Set<LocalDate> datas = new HashSet<>();
        sessoes.forEach(s -> datas.add(s.data()));
        Ofensiva.Resultado o = Ofensiva.calcular(datas, descansos, hoje);
        JsonNode of = esperado.get("ofensiva");
        assertEquals(of.get("atual").asInt(), o.atual());
        assertEquals(of.get("melhor").asInt(), o.melhor());
        assertEquals(of.get("registrouHoje").asBoolean(), o.registrouHoje());
        assertEquals(of.get("descansoHoje").asBoolean(), o.descansoHoje());

        List<String> desbloqueadas = new ArrayList<>();
        esperado.get("conquistasDesbloqueadas").forEach(a -> desbloqueadas.add(a.asString()));
        assertEquals(desbloqueadas, Conquistas.alcancadas(metricas));
    }
}
