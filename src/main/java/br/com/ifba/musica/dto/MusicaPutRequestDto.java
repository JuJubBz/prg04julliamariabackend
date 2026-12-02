package br.com.ifba.musica.dto;

import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/** Request body for replacing a song's editable fields. */
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MusicaPutRequestDto extends MusicaPostRequestDto {
}
