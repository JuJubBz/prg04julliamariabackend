package br.com.ifba.musica.dto;

import br.com.ifba.infrastructure.entity.TipoItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Public song representation returned by the API. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MusicaGetResponseDto {
    private Long id;
    private TipoItem tipo;
    private String nome;
    private String artista;
    private String descricao;
}
