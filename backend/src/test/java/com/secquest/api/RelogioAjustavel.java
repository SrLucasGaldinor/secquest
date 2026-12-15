package com.secquest.api;

import com.secquest.config.ClockConfig;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

/** Relógio de teste: fica parado até o teste mudar o instante. */
class RelogioAjustavel extends Clock {

    private Instant agora = Instant.parse("2026-12-16T15:00:00Z");

    void ajustar(String instanteUtc) {
        agora = Instant.parse(instanteUtc);
    }

    @Override
    public Instant instant() {
        return agora;
    }

    @Override
    public ZoneId getZone() {
        return ClockConfig.FUSO_DO_APP;
    }

    @Override
    public Clock withZone(ZoneId zona) {
        return Clock.fixed(agora, zona);
    }
}
