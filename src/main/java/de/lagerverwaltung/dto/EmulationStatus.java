package de.lagerverwaltung.dto;

import java.time.Instant;

public record EmulationStatus(boolean running, Instant startedAt, Instant endsAt, int created, int rejected,
        int finished) {
}
