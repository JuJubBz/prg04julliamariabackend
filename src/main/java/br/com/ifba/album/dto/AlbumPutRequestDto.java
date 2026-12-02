package br.com.ifba.album.dto;

import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/** Request body for replacing an album's editable fields. */
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AlbumPutRequestDto extends AlbumPostRequestDto {
}
