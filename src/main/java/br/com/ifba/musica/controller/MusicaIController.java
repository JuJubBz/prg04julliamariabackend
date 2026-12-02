package br.com.ifba.musica.controller;

import br.com.ifba.musica.dto.MusicaPostRequestDto;
import br.com.ifba.musica.dto.MusicaPutRequestDto;
import org.springframework.http.ResponseEntity;

/** Contrato REST para operações de músicas. */
public interface MusicaIController {
    ResponseEntity<?> findAll(String q);
    ResponseEntity<?> save(MusicaPostRequestDto dados);
    ResponseEntity<?> update(Long id, MusicaPutRequestDto dados);
    ResponseEntity<?> delete(Long id);
    ResponseEntity<?> findById(Long id);
    ResponseEntity<?> findByNome(String nome);
}
