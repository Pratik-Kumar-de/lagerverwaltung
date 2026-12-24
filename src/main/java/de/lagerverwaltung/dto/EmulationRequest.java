package de.lagerverwaltung.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Obergrenzen, sonst läuft der Lagerbestand in Sekunden leer
public record EmulationRequest(
        @Schema(example = "2") @NotNull @Min(1) @Max(60) Integer durationMinutes,
        @Schema(example = "30") @NotNull @Min(1) @Max(600) Integer ordersPerMinute) {
}
