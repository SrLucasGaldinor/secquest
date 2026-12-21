package com.secquest.regras;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Lê os vetores gerados pelo código original do protótipo. Nunca edite um vetor para um teste passar. */
final class Vetores {

    static JsonNode ler(String nome) {
        try (InputStream entrada = Vetores.class.getResourceAsStream("/vetores/" + nome)) {
            return JsonMapper.builder().build().readTree(entrada);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
