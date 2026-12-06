package br.com.ifba.catalogo.controller;

import br.com.ifba.catalogo.dto.ItemPostRequestDto;
import br.com.ifba.catalogo.dto.ItemPutRequestDto;
import br.com.ifba.infrastructure.entity.TipoItem;
import org.springframework.http.ResponseEntity;

/** Contrato REST para consultas e criação agregadas do catálogo. */
public interface CatalogoIController {
    ResponseEntity<?> findAll(TipoItem tipo, String q);
    ResponseEntity<?> save(ItemPostRequestDto dados);
    ResponseEntity<?> findById(Long id);
    ResponseEntity<?> update(Long id, ItemPutRequestDto dados);
    ResponseEntity<?> delete(Long id);
}
