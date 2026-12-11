package br.com.ifba.avaliacao.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para publicar uma avaliação (POST).
 * O autor vem do token; o item é informado pelo ID.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AvaliacaoPostRequestDto {

    /** Texto da avaliação. */
    @NotBlank
    @Size(max = 2000)
    @JsonProperty(value = "texto")
    private String texto;

    /** ID do item musical avaliado. */
    @NotNull
    @JsonProperty(value = "itemId")
    private Long itemId;
}
