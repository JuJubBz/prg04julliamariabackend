package br.com.ifba.musica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Request body for creating a song. */
@Data
@NoArgsConstructor
public class MusicaPostRequestDto {
    @NotBlank
    @Size(max = 180)
    private String nome;

    @Size(max = 180)
    private String artista;

    @Size(max = 1000)
    private String descricao;
}
