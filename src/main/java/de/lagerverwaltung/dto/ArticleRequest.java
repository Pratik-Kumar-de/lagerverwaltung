package de.lagerverwaltung.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Längen wie in der DB, sonst kommt 500 statt 400
public record ArticleRequest(
        @Schema(example = "ART-051") @NotBlank @Size(max = 30) String sku,
        @Schema(example = "Kreuzschlitz-Schraube") @NotBlank @Size(max = 100) String name) {
}
