package br.com.ifba.banda.dto;

import br.com.ifba.infrastructure.entity.TipoItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Public band representation returned by the API. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BandaGetResponseDto {
    private Long id;
    private TipoItem tipo;
    private String nome;
    private String artista;
    private String descricao;
}
