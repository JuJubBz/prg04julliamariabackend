package br.com.ifba.banda.controller;

import br.com.ifba.banda.dto.BandaPostRequestDto;
import br.com.ifba.banda.dto.BandaPutRequestDto;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

/** Contrato REST para operações de bandas. */
public interface BandaIController {
    ResponseEntity<?> findAll(String q, Pageable pageable);
    ResponseEntity<?> save(BandaPostRequestDto dados);
    ResponseEntity<?> update(Long id, BandaPutRequestDto dados);
    ResponseEntity<?> delete(Long id);
    ResponseEntity<?> findById(Long id);
    ResponseEntity<?> findByNome(String nome);
}
