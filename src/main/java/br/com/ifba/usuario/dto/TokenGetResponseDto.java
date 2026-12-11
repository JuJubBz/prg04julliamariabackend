package br.com.ifba.usuario.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída do login: token JWT e o tipo ("Bearer").
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TokenGetResponseDto {

    /** Token JWT. */
    @JsonProperty(value = "token")
    private String token;

    /** Tipo do token (Bearer). */
    @JsonProperty(value = "tipo")
    private String tipo;
}
