package br.com.ifba.avaliacao.dto;

import br.com.ifba.infrastructure.entity.TipoItem;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de uma avaliação.
 *
 * id, texto e publicadaEm são copiados pelo ObjectMapperUtil; os dados do autor, do item
 * e a contagem de votos não existem na entidade com esse formato e são preenchidos pelo Service.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AvaliacaoGetResponseDto {

    /** Identificador gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Texto da avaliação. */
    @JsonProperty(value = "texto")
    private String texto;

    /** Data de publicação (UTC). */
    @JsonProperty(value = "publicadaEm")
    private Instant publicadaEm;

    /** ID do autor. */
    @JsonProperty(value = "autorId")
    private Long autorId;

    /** Nome do autor. */
    @JsonProperty(value = "autor")
    private String nomeAutor;

    /** ID do item avaliado. */
    @JsonProperty(value = "itemId")
    private Long itemId;

    /** Tipo do item avaliado. */
    @JsonProperty(value = "tipoItem")
    private TipoItem tipoItem;

    /** Nome do item avaliado. */
    @JsonProperty(value = "itemNome")
    private String itemNome;

    /** Quantidade de votos "útil". */
    @JsonProperty(value = "votosUteis")
    private long votosUteis;

    /** Quantidade de votos "não útil". */
    @JsonProperty(value = "votosNaoUteis")
    private long votosNaoUteis;
}
