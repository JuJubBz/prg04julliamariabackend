package br.com.ifba.banda.dto;

import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/** Request body for replacing a band's editable fields. */
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BandaPutRequestDto extends BandaPostRequestDto {
}
