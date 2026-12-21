package com.secquest.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/** V1 a V4 com dados, como o app real, e depois as migrações novas: nada se perde. */
class UpgradeDoBancoTest {

    @Test
    void migrarDaV4ParaAUltimaNaoPerdeDados() {
        var banco = new DriverManagerDataSource(
                "jdbc:h2:mem:upgrade;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
        Flyway.configure().dataSource(banco).target("4").load().migrate();
        var jdbc = new JdbcTemplate(banco);
        jdbc.update("INSERT INTO atividade (categoria, nome, unidade, total, feito, criada_em) "
                + "VALUES ('ESTUDO', 'Trilha', 'SALAS', 10, 4, CURRENT_TIMESTAMP)");
        jdbc.update("INSERT INTO registro (atividade_id, data, minutos, paginas, unidades, nota, criado_em) "
                + "VALUES (1, DATE '2026-12-10', 45, 0, 4, 'nota', CURRENT_TIMESTAMP)");
        jdbc.update("INSERT INTO descanso (data, criado_em) VALUES (DATE '2026-12-11', CURRENT_TIMESTAMP)");

        Flyway.configure().dataSource(banco).load().migrate();

        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM atividade", Integer.class));
        assertEquals(45, jdbc.queryForObject("SELECT minutos FROM registro", Integer.class));
        assertEquals("nota", jdbc.queryForObject("SELECT nota FROM registro", String.class));
        assertEquals(0, jdbc.queryForObject("SELECT bonus_xp FROM registro", Integer.class));
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM descanso", Integer.class));
        assertEquals("8", Flyway.configure().dataSource(banco).load().info().current().getVersion().getVersion());
    }
}
