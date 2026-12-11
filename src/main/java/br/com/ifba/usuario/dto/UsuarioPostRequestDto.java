package br.com.ifba.usuario.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para cadastrar um usuário (POST /api/auth/cadastro).
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioPostRequestDto {

    /** Nome do usuário. */
    @NotBlank
    @Size(max = 100)
    @JsonProperty(value = "nome")
    private String nome;

    /** E-mail (login). */
    @NotBlank
    @Email
    @Size(max = 180)
    @JsonProperty(value = "email")
    private String email;

    /** Senha (8 a 72 caracteres); só o hash é gravado. */
    @NotBlank
    @Size(min = 8, max = 72)
    @JsonProperty(value = "senha")
    private String senha;
}
