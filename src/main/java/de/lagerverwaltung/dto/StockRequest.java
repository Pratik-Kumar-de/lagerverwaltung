package de.lagerverwaltung.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record StockRequest(
        @NotNull Long articleId,
        @NotNull Long locationId,
        // Max gegen Tippfehler wie 1000000
        @NotNull @Positive @Max(10000) Integer quantity,
        // ohne Login, der Name kommt in die Historie
        @NotBlank @Size(max = 100) String performedBy) {
}
