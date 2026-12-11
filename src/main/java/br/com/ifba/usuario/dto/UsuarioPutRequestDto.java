package br.com.ifba.usuario.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada para atualizar o próprio usuário (PUT).
 * A senha é opcional: se não for enviada, a atual é mantida.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioPutRequestDto {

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

    /** Nova senha (opcional, 8 a 72 caracteres). */
    @Size(min = 8, max = 72)
    @JsonProperty(value = "senha")
    private String senha;
}
