package br.com.ifba.banda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Request body for creating a band. */
@Data
@NoArgsConstructor
public class BandaPostRequestDto {
    @NotBlank
    @Size(max = 180)
    private String nome;

    @Size(max = 1000)
    private String descricao;
}
