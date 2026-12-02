package br.com.ifba.album.controller;

import br.com.ifba.album.dto.AlbumPostRequestDto;
import br.com.ifba.album.dto.AlbumPutRequestDto;
import org.springframework.http.ResponseEntity;

/** Contrato HTTP do recurso de álbuns. */
public interface AlbumIController {
    ResponseEntity<?> findAll(String q);
    ResponseEntity<?> save(AlbumPostRequestDto dados);
    ResponseEntity<?> update(Long id, AlbumPutRequestDto dados);
    ResponseEntity<?> delete(Long id);
    ResponseEntity<?> findById(Long id);
    ResponseEntity<?> findByNome(String nome);
}
