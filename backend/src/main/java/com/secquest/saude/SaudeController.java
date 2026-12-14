package com.secquest.saude;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SaudeController {

    private static final Logger log = LoggerFactory.getLogger(SaudeController.class);

    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;
    private final String versao;

    public SaudeController(JdbcTemplate jdbcTemplate, Clock clock, @Value("${app.versao}") String versao) {
        this.jdbcTemplate = jdbcTemplate;
        this.clock = clock;
        this.versao = versao;
    }

    @GetMapping("/api/saude")
    public ResponseEntity<SaudeResposta> saude() {
        boolean bancoOk = bancoResponde();
        String estado = bancoOk ? "ok" : "falha";
        String hora = OffsetDateTime.now(clock)
                .truncatedTo(ChronoUnit.SECONDS)
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        return ResponseEntity
                .status(bancoOk ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE)
                .cacheControl(CacheControl.noStore())
                .body(new SaudeResposta(estado, estado, versao, hora));
    }

    private boolean bancoResponde() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return true;
        } catch (DataAccessException e) {
            log.warn("Falha ao consultar o banco: {}", e.getMessage());
            return false;
        }
    }
}
