package com.secquest.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Relógio único do app. O dia vira à 00:00 neste fuso. */
@Configuration
public class ClockConfig {

    public static final ZoneId FUSO_DO_APP = ZoneId.of("America/Sao_Paulo");

    @Bean
    public Clock clock() {
        return Clock.system(FUSO_DO_APP);
    }
}
