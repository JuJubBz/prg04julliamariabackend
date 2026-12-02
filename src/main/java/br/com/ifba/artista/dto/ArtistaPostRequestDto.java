package br.com.ifba.artista.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Request body for creating an artist. */
@Data
@NoArgsConstructor
public class ArtistaPostRequestDto {
    @NotBlank
    @Size(max = 180)
    private String nome;

    @Size(max = 1000)
    private String descricao;
}
