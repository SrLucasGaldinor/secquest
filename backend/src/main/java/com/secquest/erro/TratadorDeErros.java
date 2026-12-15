package com.secquest.erro;

import com.secquest.regras.ConflitoRegraException;
import com.secquest.regras.DadoInvalidoException;
import com.secquest.regras.NaoEncontradoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Todo erro da API sai como { "erro": "mensagem em português" }. */
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    @ExceptionHandler(DadoInvalidoException.class)
    ResponseEntity<ErroResposta> dadoInvalido(DadoInvalidoException e) {
        return responder(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(NaoEncontradoException.class)
    ResponseEntity<ErroResposta> naoEncontrado(NaoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ConflitoRegraException.class)
    ResponseEntity<ErroResposta> conflito(ConflitoRegraException e) {
        return responder(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErroResposta> violacaoNoBanco(DataIntegrityViolationException e) {
        log.warn("Violação de integridade", e);
        return responder(HttpStatus.CONFLICT, "A gravação entrou em conflito com os dados atuais. Atualize a tela.");
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErroResposta> inesperado(Exception e) {
        log.error("Erro inesperado", e);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno no servidor.");
    }

    /** Erros do próprio Spring MVC: corpo ilegível, parâmetro inválido, rota ou método inexistente. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception e, Object corpo, HttpHeaders cabecalhos,
            HttpStatusCode status, WebRequest requisicao) {
        String mensagem = switch (status.value()) {
            case 400 -> "Requisição inválida: confira os campos enviados.";
            case 404 -> "Recurso não encontrado.";
            case 405 -> "Operação não permitida.";
            case 415 -> "Envie os dados em JSON.";
            default -> "Não foi possível atender a requisição.";
        };
        return ResponseEntity.status(status).headers(cabecalhos).body(new ErroResposta(mensagem));
    }

    private static ResponseEntity<ErroResposta> responder(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(new ErroResposta(mensagem));
    }
}
