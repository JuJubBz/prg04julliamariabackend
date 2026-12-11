package br.com.ifba.artista.controller;

import br.com.ifba.artista.entity.Artista;
import br.com.ifba.artista.service.ArtistaIService;
import br.com.ifba.artista.dto.ArtistaGetResponseDto;
import br.com.ifba.artista.dto.ArtistaPostRequestDto;
import br.com.ifba.artista.dto.ArtistaPutRequestDto;
import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints REST para artistas. */
@RestController
@RequestMapping(path = {"/artistas", "/api/artistas"})
@RequiredArgsConstructor
public class ArtistaController implements ArtistaIController {
    private final ArtistaIService artistaService;
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista artistas e aplica o filtro opcional por nome.
     * @param q trecho opcional do nome
     * @param pageable página, tamanho e ordenação (ex.: ?page=0&size=10&sort=nome)
     * @return página de artistas encontrados e HTTP 200
     */
    @Override
    @GetMapping(path = {"", "/findall"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll(@RequestParam(name = "q", required = false) String q, Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(artistaService.findAll(q, pageable).map(c -> objectMapperUtil.map(c, ArtistaGetResponseDto.class)));
    }
    /**
     * Cadastra um artista.
     * @param dados dados do artista
     * @return artista criado e HTTP 201
     */
    @Override
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody ArtistaPostRequestDto dados) {
        Artista artista = objectMapperUtil.map(dados, Artista.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(artistaService.save(artista), ArtistaGetResponseDto.class));
    }
    /**
     * Atualiza um artista existente.
     * @param id identificador do artista
     * @param dados novos dados do artista
     * @return artista atualizado e HTTP 200
     */
    @Override
    @PutMapping(path = "/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@PathVariable("id") Long id, @Valid @RequestBody ArtistaPutRequestDto dados) {
        Artista artista = objectMapperUtil.map(dados, Artista.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(artistaService.update(id, artista), ArtistaGetResponseDto.class));
    }
    /**
     * Exclui um artista.
     * @param id identificador do artista
     * @return resposta sem conteúdo e HTTP 204
     */
    @Override
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        artistaService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
    /**
     * Busca artista por identificador.
     * @param id identificador do artista
     * @return artista encontrado e HTTP 200
     */
    @Override
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(artistaService.findById(id), ArtistaGetResponseDto.class));
    }
    /**
     * Pesquisa artistas pelo nome.
     * @param nome trecho do nome a pesquisar
     * @return artistas correspondentes e HTTP 200
     */
    @Override
    @GetMapping(path = "/findbyname/{nome}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByNome(@PathVariable("nome") String nome) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(artistaService.findByNome(nome), ArtistaGetResponseDto.class));
    }
}
