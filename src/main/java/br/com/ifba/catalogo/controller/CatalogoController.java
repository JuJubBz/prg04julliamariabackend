package br.com.ifba.catalogo.controller;

import br.com.ifba.catalogo.dto.ItemPostRequestDto;
import br.com.ifba.catalogo.dto.ItemPutRequestDto;
import br.com.ifba.catalogo.service.CatalogoIService;
import br.com.ifba.infrastructure.entity.TipoItem;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints REST agregados para o catálogo musical. */
@RestController
@RequestMapping(path = {"/api/catalogos", "/api/itens"})
@RequiredArgsConstructor
public class CatalogoController implements CatalogoIController {
    private final CatalogoIService catalogoService;

    /**
     * Pesquisa catálogo, com filtros opcionais.
     * @param tipo tipo opcional do item
     * @param q trecho opcional do nome
     * @return itens musicais e HTTP 200
     */
    @Override
    @GetMapping(path = {"", "/findall"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll(
            @RequestParam(name = "tipo", required = false) TipoItem tipo,
            @RequestParam(name = "q", required = false) String q) {
        return ResponseEntity.status(HttpStatus.OK).body(catalogoService.pesquisar(tipo, q));
    }
    /**
     * Cria item do tipo informado.
     * @param dados tipo e dados do item musical
     * @return item criado e HTTP 201
     */
    @Override
    @PostMapping(path = {"", "/save"}, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody ItemPostRequestDto dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogoService.criar(dados));
    }

    /**
     * Busca item musical pelo identificador.
     * @param id identificador do item
     * @return item encontrado e HTTP 200
     */
    @Override
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(catalogoService.buscar(id));
    }

    /**
     * Atualiza campos comuns do item sem alterar seu tipo.
     * @param id identificador do item
     * @param dados novos dados do item
     * @return item atualizado e HTTP 200
     */
    @Override
    @PutMapping(path = "/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@PathVariable("id") Long id, @Valid @RequestBody ItemPutRequestDto dados) {
        return ResponseEntity.status(HttpStatus.OK).body(catalogoService.atualizar(id, dados));
    }

    /**
     * Exclui item musical.
     * @param id identificador do item
     * @return resposta sem conteúdo e HTTP 204
     */
    @Override
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        catalogoService.excluir(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
