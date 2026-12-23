package de.lagerverwaltung.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConfirmRequest(@NotBlank @Size(max = 100) String performedBy) {
}
