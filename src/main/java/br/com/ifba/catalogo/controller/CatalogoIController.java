package br.com.ifba.catalogo.controller;

import br.com.ifba.catalogo.dto.ItemDtos.Criar;
import br.com.ifba.catalogo.dto.ItemDtos.Atualizar;
import br.com.ifba.infrastructure.entity.TipoItem;
import org.springframework.http.ResponseEntity;

/** Contrato REST para consultas e criação agregadas do catálogo. */
public interface CatalogoIController {
    ResponseEntity<?> findAll(TipoItem tipo, String q);
    ResponseEntity<?> save(Criar dados);
    ResponseEntity<?> findById(Long id);
    ResponseEntity<?> update(Long id, Atualizar dados);
    ResponseEntity<?> delete(Long id);
}
