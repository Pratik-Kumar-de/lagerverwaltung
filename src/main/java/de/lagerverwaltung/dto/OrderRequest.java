package de.lagerverwaltung.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Objects;

public record OrderRequest(
        @NotBlank @Size(max = 100) String customerName,
        @NotBlank @Size(max = 100) String performedBy,
        @NotEmpty List<@NotNull @Valid OrderLineRequest> lines) {

    // sonst meckert erst die DB, und die Meldung versteht keiner
    @JsonIgnore
    @AssertTrue(message = "jeder Artikel nur einmal")
    public boolean isArticleOnlyOnce() {
        if (lines == null) {
            return true;
        }
        List<Long> ids = lines.stream().filter(Objects::nonNull).map(OrderLineRequest::articleId).toList();
        return ids.stream().distinct().count() == ids.size();
    }
}
