package br.com.ifba.artista.controller;

import br.com.ifba.artista.dto.ArtistaPostRequestDto;
import br.com.ifba.artista.dto.ArtistaPutRequestDto;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

/** Contrato REST para operações de artistas. */
public interface ArtistaIController {
    ResponseEntity<?> findAll(String q, Pageable pageable);
    ResponseEntity<?> save(ArtistaPostRequestDto dados);
    ResponseEntity<?> update(Long id, ArtistaPutRequestDto dados);
    ResponseEntity<?> delete(Long id);
    ResponseEntity<?> findById(Long id);
    ResponseEntity<?> findByNome(String nome);
}
