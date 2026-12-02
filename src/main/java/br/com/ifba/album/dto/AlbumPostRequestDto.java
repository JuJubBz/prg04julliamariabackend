package br.com.ifba.album.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Request body for creating an album. */
@Data
@NoArgsConstructor
public class AlbumPostRequestDto {
    @NotBlank
    @Size(max = 180)
    private String nome;

    @Size(max = 180)
    private String artista;

    @Size(max = 1000)
    private String descricao;
}
