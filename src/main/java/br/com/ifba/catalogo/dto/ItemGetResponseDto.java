package br.com.ifba.catalogo.dto;

import br.com.ifba.infrastructure.entity.TipoItem;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de um item do catálogo.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItemGetResponseDto {

    /** Identificador gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Tipo do item musical. */
    @JsonProperty(value = "tipo")
    private TipoItem tipo;

    /** Nome. */
    @JsonProperty(value = "nome")
    private String nome;

    /** Artista responsável. */
    @JsonProperty(value = "artista")
    private String artista;

    /** Descrição. */
    @JsonProperty(value = "descricao")
    private String descricao;
}
