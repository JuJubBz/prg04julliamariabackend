package br.com.ifba.avaliacao.controller;

import br.com.ifba.avaliacao.dto.AvaliacaoPostRequestDto;
import br.com.ifba.avaliacao.dto.AvaliacaoPutRequestDto;
import br.com.ifba.avaliacao.dto.VotoPostRequestDto;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

/** Contrato REST para avaliações e votos. */
public interface AvaliacaoIController {
    ResponseEntity<?> findAll(Long itemId);
    ResponseEntity<?> findById(Long id);
    ResponseEntity<?> save(AvaliacaoPostRequestDto dados, Authentication auth);
    ResponseEntity<?> update(Long id, AvaliacaoPutRequestDto dados, Authentication auth);
    ResponseEntity<?> delete(Long id, Authentication auth);
    ResponseEntity<?> vote(Long id, VotoPostRequestDto dados, Authentication auth);
    ResponseEntity<?> removeVote(Long id, Authentication auth);
}
