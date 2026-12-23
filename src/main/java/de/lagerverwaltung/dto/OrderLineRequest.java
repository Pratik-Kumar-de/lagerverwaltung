package de.lagerverwaltung.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderLineRequest(
        @NotNull Long articleId,
        @NotNull @Positive @Max(10000) Integer quantity) {
}
