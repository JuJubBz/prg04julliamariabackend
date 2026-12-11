package br.com.ifba.catalogo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para atualizar um item do catálogo (PUT /update/{id}).
 * O tipo não pode ser alterado; o {@code id} vai na URL.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItemPutRequestDto {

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
