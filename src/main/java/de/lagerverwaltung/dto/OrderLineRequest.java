package de.lagerverwaltung.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderLineRequest(
        @Schema(example = "1") @NotNull Long articleId,
        @Schema(example = "2") @NotNull @Positive @Max(10000) Integer quantity) {
}
