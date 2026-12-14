package com.secquest.saude;

/** Corpo da resposta de GET /api/saude. */
public record SaudeResposta(String status, String banco, String versao, String horaServidor) {
}
