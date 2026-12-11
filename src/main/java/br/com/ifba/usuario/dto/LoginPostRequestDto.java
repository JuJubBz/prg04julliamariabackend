package br.com.ifba.usuario.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para autenticação (POST /api/auth/login).
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginPostRequestDto {

    /** E-mail cadastrado. */
    @NotBlank
    @Email
    @JsonProperty(value = "email")
    private String email;

    /** Senha. */
    @NotBlank
    @JsonProperty(value = "senha")
    private String senha;
}
