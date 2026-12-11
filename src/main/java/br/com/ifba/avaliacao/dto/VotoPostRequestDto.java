package br.com.ifba.avaliacao.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para votar se uma avaliação é útil (POST /{id}/votos).
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class VotoPostRequestDto {

    /** true para útil, false para não útil. */
    @NotNull
    @JsonProperty(value = "util")
    private Boolean util;
}
