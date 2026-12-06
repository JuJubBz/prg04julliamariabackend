package br.com.ifba.catalogo.service;

import br.com.ifba.catalogo.dto.ItemGetResponseDto;
import br.com.ifba.catalogo.dto.ItemPostRequestDto;
import br.com.ifba.catalogo.dto.ItemPutRequestDto;
import br.com.ifba.infrastructure.entity.TipoItem;
import java.util.List;

/** Contrato de operações agregadas sobre todos os tipos de item musical. */
public interface CatalogoIService {
    List<ItemGetResponseDto> pesquisar(TipoItem tipo, String q);
    ItemGetResponseDto criar(ItemPostRequestDto dados);
    ItemGetResponseDto buscar(Long id);
    ItemGetResponseDto atualizar(Long id, ItemPutRequestDto dados);
    void excluir(Long id);
}
