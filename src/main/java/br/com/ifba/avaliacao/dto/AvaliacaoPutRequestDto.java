package br.com.ifba.avaliacao.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para atualizar o texto de uma avaliação (PUT).
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AvaliacaoPutRequestDto {

    /** Novo texto da avaliação. */
    @NotBlank
    @Size(max = 2000)
    @JsonProperty(value = "texto")
    private String texto;
}
