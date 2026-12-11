package br.com.ifba.usuario.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de saída de um usuário. Nunca expõe senha ou hash.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioGetResponseDto {

    /** Identificador gerado pelo banco. */
    @JsonProperty(value = "id")
    private Long id;

    /** Nome do usuário. */
    @JsonProperty(value = "nome")
    private String nome;

    /** E-mail do usuário. */
    @JsonProperty(value = "email")
    private String email;
}
