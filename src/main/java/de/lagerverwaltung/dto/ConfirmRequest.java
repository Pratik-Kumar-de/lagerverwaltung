package de.lagerverwaltung.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConfirmRequest(@Schema(example = "Anna") @NotBlank @Size(max = 100) String performedBy) {
}
