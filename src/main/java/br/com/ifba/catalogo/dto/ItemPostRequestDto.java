package br.com.ifba.catalogo.dto;

import br.com.ifba.infrastructure.entity.TipoItem;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para cadastrar qualquer item do catálogo (POST /api/itens).
 * O campo {@code tipo} define se é álbum, artista, banda ou música.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItemPostRequestDto {

    /** Tipo do item: ARTISTA, BANDA, ALBUM ou MUSICA. */
    @NotNull
    @JsonProperty(value = "tipo")
    private TipoItem tipo;

    /** Nome do item. */
    @NotBlank
    @Size(max = 180)
    @JsonProperty(value = "nome")
    private String nome;

    /** Artista responsável (álbum e música). */
    @Size(max = 180)
    @JsonProperty(value = "artista")
    private String artista;

    /** Descrição opcional. */
    @Size(max = 1000)
    @JsonProperty(value = "descricao")
    private String descricao;
}
