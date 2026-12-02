package br.com.ifba.artista.dto;

import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/** Request body for replacing an artist's editable fields. */
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ArtistaPutRequestDto extends ArtistaPostRequestDto {
}
