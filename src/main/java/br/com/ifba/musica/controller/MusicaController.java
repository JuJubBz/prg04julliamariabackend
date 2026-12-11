package br.com.ifba.musica.controller;

import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.musica.entity.Musica;
import br.com.ifba.musica.service.MusicaIService;
import br.com.ifba.musica.dto.MusicaGetResponseDto;
import br.com.ifba.musica.dto.MusicaPostRequestDto;
import br.com.ifba.musica.dto.MusicaPutRequestDto;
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

/** Endpoints REST para músicas. */
@RestController
@RequestMapping(path = {"/musicas", "/api/musicas"})
@RequiredArgsConstructor
public class MusicaController implements MusicaIController {
    private final MusicaIService musicaService;
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista músicas e aplica o filtro opcional por nome.
     * @param q trecho opcional do nome
     * @param pageable página, tamanho e ordenação (ex.: ?page=0&size=10&sort=nome)
     * @return página de músicas encontradas e HTTP 200
     */
    @Override
    @GetMapping(path = {"", "/findall"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll(@RequestParam(name = "q", required = false) String q, Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(musicaService.findAll(q, pageable).map(c -> objectMapperUtil.map(c, MusicaGetResponseDto.class)));
    }

    /**
     * Cadastra uma música.
     * @param dados dados da música
     * @return música criada e HTTP 201
     */
    @Override
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody MusicaPostRequestDto dados) {
        Musica musica = objectMapperUtil.map(dados, Musica.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(musicaService.save(musica), MusicaGetResponseDto.class));
    }

    /**
     * Atualiza uma música existente.
     * @param id identificador da música
     * @param dados novos dados da música
     * @return música atualizada e HTTP 200
     */
    @Override
    @PutMapping(path = "/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@PathVariable("id") Long id, @Valid @RequestBody MusicaPutRequestDto dados) {
        Musica musica = objectMapperUtil.map(dados, Musica.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(musicaService.update(id, musica), MusicaGetResponseDto.class));
    }

    /**
     * Exclui uma música.
     * @param id identificador da música
     * @return resposta sem conteúdo e HTTP 204
     */
    @Override
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        musicaService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Busca uma música pelo identificador.
     * @param id identificador da música
     * @return música encontrada e HTTP 200
     */
    @Override
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(musicaService.findById(id), MusicaGetResponseDto.class));
    }

    /**
     * Pesquisa músicas pelo nome.
     * @param nome trecho do nome a pesquisar
     * @return músicas correspondentes e HTTP 200
     */
    @Override
    @GetMapping(path = "/findbyname/{nome}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByNome(@PathVariable("nome") String nome) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(musicaService.findByNome(nome), MusicaGetResponseDto.class));
    }
}
