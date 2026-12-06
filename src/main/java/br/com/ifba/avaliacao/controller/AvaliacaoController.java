package br.com.ifba.avaliacao.controller;

import br.com.ifba.avaliacao.dto.AvaliacaoPostRequestDto;
import br.com.ifba.avaliacao.dto.AvaliacaoPutRequestDto;
import br.com.ifba.avaliacao.dto.VotoPostRequestDto;
import br.com.ifba.avaliacao.service.AvaliacaoIService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints REST para avaliações e votos. */
@RestController
@RequestMapping(path = "/api/avaliacoes")
@RequiredArgsConstructor
public class AvaliacaoController implements AvaliacaoIController {
    private final AvaliacaoIService avaliacaoService;

    /**
     * Lista avaliações, com filtro opcional por item.
     * @param itemId identificador opcional do item musical
     * @return avaliações encontradas e HTTP 200
     */
    @Override
    @GetMapping(path = {"", "/findall"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll(@RequestParam(name = "itemId", required = false) Long itemId) {
        return ResponseEntity.status(HttpStatus.OK).body(avaliacaoService.listar(itemId));
    }

    /**
     * Busca avaliação pelo identificador.
     * @param id identificador da avaliação
     * @return avaliação encontrada e HTTP 200
     */
    @Override
    @GetMapping(path = {"/{id}", "/findbyid/{id}"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(avaliacaoService.buscar(id));
    }

    /**
     * Publica uma avaliação em nome do usuário autenticado.
     * @param dados texto e identificador do item avaliado
     * @param auth identidade autenticada pelo token
     * @return avaliação criada e HTTP 201
     */
    @Override
    @PostMapping(path = {"", "/save"}, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody AvaliacaoPostRequestDto dados, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(avaliacaoService.criar(dados, auth.getName()));
    }

    /**
     * Atualiza uma avaliação do usuário autenticado.
     * @param id identificador da avaliação
     * @param dados novos dados da avaliação
     * @param auth identidade autenticada pelo token
     * @return avaliação atualizada e HTTP 200
     */
    @Override
    @PutMapping(path = {"/{id}", "/update/{id}"}, consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@PathVariable("id") Long id, @Valid @RequestBody AvaliacaoPutRequestDto dados, Authentication auth) {
        return ResponseEntity.status(HttpStatus.OK).body(avaliacaoService.atualizar(id, dados, auth.getName()));
    }

    /**
     * Exclui uma avaliação do usuário autenticado.
     * @param id identificador da avaliação
     * @param auth identidade autenticada pelo token
     * @return resposta sem conteúdo e HTTP 204
     */
    @Override
    @DeleteMapping(path = {"/{id}", "/delete/{id}"})
    public ResponseEntity<?> delete(@PathVariable("id") Long id, Authentication auth) {
        avaliacaoService.excluir(id, auth.getName());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Registra um voto útil ou não útil.
     * @param id identificador da avaliação
     * @param dados valor do voto
     * @param auth identidade autenticada pelo token
     * @return resposta sem corpo e HTTP 201
     */
    @Override
    @PostMapping(path = "/{id}/votos", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> vote(@PathVariable("id") Long id, @Valid @RequestBody VotoPostRequestDto dados, Authentication auth) {
        avaliacaoService.votar(id, dados, auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * Remove o voto do usuário autenticado.
     * @param id identificador da avaliação
     * @param auth identidade autenticada pelo token
     * @return resposta sem conteúdo e HTTP 204
     */
    @Override
    @DeleteMapping(path = "/{id}/votos")
    public ResponseEntity<?> removeVote(@PathVariable("id") Long id, Authentication auth) {
        avaliacaoService.removerVoto(id, auth.getName());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
