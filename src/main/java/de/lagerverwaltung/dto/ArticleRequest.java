package de.lagerverwaltung.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Längen wie in der DB, sonst kommt 500 statt 400
public record ArticleRequest(
        @NotBlank @Size(max = 30) String sku,
        @NotBlank @Size(max = 100) String name) {
}
