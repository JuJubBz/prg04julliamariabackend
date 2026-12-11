package br.com.ifba.album.controller;

import br.com.ifba.album.entity.Album;
import br.com.ifba.album.service.AlbumIService;
import br.com.ifba.album.dto.AlbumGetResponseDto;
import br.com.ifba.album.dto.AlbumPostRequestDto;
import br.com.ifba.album.dto.AlbumPutRequestDto;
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

/** Endpoints REST para consultar e administrar álbuns. */
@RestController
@RequestMapping(path = {"/albuns", "/api/albuns", "/albums"})
@RequiredArgsConstructor
public class AlbumController implements AlbumIController {
    private final AlbumIService albumService;
    private final ObjectMapperUtil objectMapperUtil;

    /** Lista os álbuns cadastrados, página por página, com filtro opcional por nome.
     * @param q trecho opcional do nome
     * @param pageable página, tamanho e ordenação (ex.: ?page=0&size=10&sort=nome)
     * @return página de álbuns e HTTP 200
     */
    @Override
    @GetMapping(path = {"", "/findall"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll(@RequestParam(name = "q", required = false) String q, Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(albumService.findAll(q, pageable).map(c -> objectMapperUtil.map(c, AlbumGetResponseDto.class)));
    }

    /** Cadastra um álbum.
     * @param dados dados do álbum
     * @return álbum criado e HTTP 201
     */
    @Override
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody AlbumPostRequestDto dados) {
        Album album = objectMapperUtil.map(dados, Album.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(albumService.save(album), AlbumGetResponseDto.class));
    }

    /** Atualiza os dados de um álbum existente.
     * @param id identificador do álbum
     * @param dados novos dados do álbum
     * @return álbum atualizado e HTTP 200
     */
    @Override
    @PutMapping(path = "/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@PathVariable("id") Long id, @Valid @RequestBody AlbumPutRequestDto dados) {
        Album album = objectMapperUtil.map(dados, Album.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(albumService.update(id, album), AlbumGetResponseDto.class));
    }

    /** Exclui um álbum.
     * @param id identificador do álbum
     * @return resposta sem corpo e HTTP 204
     */
    @Override
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        albumService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /** Busca um álbum pelo identificador.
     * @param id identificador do álbum
     * @return álbum encontrado e HTTP 200
     */
    @Override
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(albumService.findById(id), AlbumGetResponseDto.class));
    }

    /** Pesquisa álbuns pelo nome.
     * @param nome trecho do nome a pesquisar
     * @return álbuns correspondentes e HTTP 200
     */
    @Override
    @GetMapping(path = "/findbyname/{nome}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByNome(@PathVariable("nome") String nome) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(albumService.findByNome(nome), AlbumGetResponseDto.class));
    }
}
