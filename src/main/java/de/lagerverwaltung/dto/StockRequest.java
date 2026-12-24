package de.lagerverwaltung.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record StockRequest(
        @Schema(example = "1") @NotNull Long articleId,
        @Schema(example = "1") @NotNull Long locationId,
        // Max gegen Tippfehler wie 1000000
        @Schema(example = "5") @NotNull @Positive @Max(10000) Integer quantity,
        // ohne Login, der Name kommt in die Historie
        @Schema(example = "Anna") @NotBlank @Size(max = 100) String performedBy) {
}
