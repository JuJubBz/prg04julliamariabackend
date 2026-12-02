package br.com.ifba.album.dto;

import br.com.ifba.infrastructure.entity.TipoItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Public album representation returned by the API. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlbumGetResponseDto {
    private Long id;
    private TipoItem tipo;
    private String nome;
    private String artista;
    private String descricao;
}
