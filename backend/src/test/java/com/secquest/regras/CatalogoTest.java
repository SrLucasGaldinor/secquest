package com.secquest.regras;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

class CatalogoTest {

    private final JsonNode json = Vetores.ler("catalogo-loja-conquistas.json");

    @Test
    void badgesIguaisAosDoPrototipo() {
        List<Catalogo.Badge> esperados = json.get("badges").valueStream()
                .map(b -> new Catalogo.Badge(texto(b, "id"), texto(b, "grupo"), texto(b, "nome"),
                        b.get("preco").asInt()))
                .toList();
        assertEquals(esperados, Catalogo.BADGES);
        assertEquals(31, Catalogo.BADGES.size());
        assertEquals(9770, Catalogo.BADGES.stream().mapToInt(Catalogo.Badge::preco).sum());
        assertEquals(List.of(7L, 8L, 8L, 5L, 3L), Catalogo.GRUPOS.stream()
                .map(g -> Catalogo.BADGES.stream().filter(b -> b.grupo().equals(g.id())).count()).toList());
        assertEquals(json.get("grupos_de_badges").valueStream().map(g -> texto(g, "label")).toList(),
                Catalogo.GRUPOS.stream().map(Catalogo.Grupo::nome).toList());
    }

    @Test
    void bonusIguaisAosDoPrototipo() {
        assertEquals(6, Catalogo.BONUS.size());
        for (int i = 0; i < 6; i++) {
            JsonNode e = json.get("bonus_de_xp").get(i);
            Catalogo.Bonus b = Catalogo.BONUS.get(i);
            assertEquals(texto(e, "id"), b.id());
            assertEquals(e.get("multiplicador").asInt(), b.multiplicador());
            assertEquals(e.get("horas").asInt(), b.horas());
            assertEquals(e.get("preco").asInt(), b.preco());
            assertEquals(e.get("ofensiva_minima").asInt(), b.ofensivaMinima());
            assertEquals(texto(e, "nome"), b.nome());
        }
    }

    @Test
    void conquistasIguaisAsDoPrototipo() {
        List<Catalogo.Conquista> esperadas = json.get("conquistas").valueStream()
                .map(a -> new Catalogo.Conquista(texto(a, "id"), texto(a, "familia"), texto(a, "dificuldade"),
                        texto(a, "metrica"), a.get("meta").asLong(), texto(a, "unidade"), texto(a, "formato"),
                        texto(a, "nome"), texto(a, "descricao")))
                .toList();
        assertEquals(esperadas, Catalogo.CONQUISTAS);
        assertEquals(50, Catalogo.CONQUISTAS.size());
        assertEquals(java.util.Map.of("reg", 9L, "ofe", 7L, "con", 6L, "vol", 5L, "est", 4L, "lei", 4L, "mis", 4L,
                "rnk", 4L, "loj", 4L, "prj", 3L), contar(Catalogo.Conquista::familia));
        assertEquals(java.util.Map.of("Fácil", 12L, "Média", 16L, "Difícil", 15L, "Épica", 7L),
                contar(Catalogo.Conquista::dificuldade));
    }

    private static java.util.Map<String, Long> contar(Function<Catalogo.Conquista, String> por) {
        return Catalogo.CONQUISTAS.stream().collect(Collectors.groupingBy(por, Collectors.counting()));
    }

    private static String texto(JsonNode no, String campo) {
        JsonNode valor = no.get(campo);
        return valor.isNull() ? null : valor.asString();
    }
}
