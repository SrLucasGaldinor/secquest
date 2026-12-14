package com.secquest.saude;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.secquest.config.ClockConfig;
import java.time.Clock;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SaudeController.class)
class SaudeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JdbcTemplate jdbcTemplate;

    @TestBean
    private Clock clock;

    // 02:30 UTC do dia 15 ainda é 23:30 do dia 14 em São Paulo.
    static Clock clock() {
        return Clock.fixed(Instant.parse("2026-12-15T02:30:00Z"), ClockConfig.FUSO_DO_APP);
    }

    @Test
    void respondeOkQuandoBancoResponde() throws Exception {
        when(jdbcTemplate.queryForObject("SELECT 1", Integer.class)).thenReturn(1);

        mockMvc.perform(get("/api/saude"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"))
                .andExpect(jsonPath("$.banco").value("ok"))
                .andExpect(jsonPath("$.versao").value("0.1.0"))
                .andExpect(jsonPath("$.horaServidor").value("2026-12-14T23:30:00-03:00"));
    }

    @Test
    void responde503QuandoBancoFalha() throws Exception {
        when(jdbcTemplate.queryForObject("SELECT 1", Integer.class))
                .thenThrow(new CannotGetJdbcConnectionException("banco indisponível"));

        mockMvc.perform(get("/api/saude"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value("falha"))
                .andExpect(jsonPath("$.banco").value("falha"))
                .andExpect(jsonPath("$.versao").value("0.1.0"));
    }
}
