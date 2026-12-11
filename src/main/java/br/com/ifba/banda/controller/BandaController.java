package br.com.ifba.banda.controller;

import br.com.ifba.banda.entity.Banda;
import br.com.ifba.banda.service.BandaIService;
import br.com.ifba.banda.dto.BandaGetResponseDto;
import br.com.ifba.banda.dto.BandaPostRequestDto;
import br.com.ifba.banda.dto.BandaPutRequestDto;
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

/** Endpoints REST para bandas. */
@RestController
@RequestMapping(path = {"/bandas", "/api/bandas"})
@RequiredArgsConstructor
public class BandaController implements BandaIController {
    private final BandaIService bandaService;
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Lista bandas e aplica o filtro opcional por nome.
     * @param q trecho opcional do nome
     * @param pageable página, tamanho e ordenação (ex.: ?page=0&size=10&sort=nome)
     * @return página de bandas encontradas e HTTP 200
     */
    @Override
    @GetMapping(path = {"", "/findall"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll(@RequestParam(name = "q", required = false) String q, Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(bandaService.findAll(q, pageable).map(c -> objectMapperUtil.map(c, BandaGetResponseDto.class)));
    }

    /**
     * Cadastra uma banda.
     * @param dados dados da banda
     * @return banda criada e HTTP 201
     */
    @Override
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody BandaPostRequestDto dados) {
        Banda banda = objectMapperUtil.map(dados, Banda.class);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(objectMapperUtil.map(bandaService.save(banda), BandaGetResponseDto.class));
    }

    /**
     * Atualiza uma banda existente.
     * @param id identificador da banda
     * @param dados novos dados da banda
     * @return banda atualizada e HTTP 200
     */
    @Override
    @PutMapping(path = "/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@PathVariable("id") Long id, @Valid @RequestBody BandaPutRequestDto dados) {
        Banda banda = objectMapperUtil.map(dados, Banda.class);
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(bandaService.update(id, banda), BandaGetResponseDto.class));
    }

    /**
     * Exclui uma banda.
     * @param id identificador da banda
     * @return resposta sem conteúdo e HTTP 204
     */
    @Override
    @DeleteMapping(path = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        bandaService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * Busca uma banda pelo identificador.
     * @param id identificador da banda
     * @return banda encontrada e HTTP 200
     */
    @Override
    @GetMapping(path = "/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.map(bandaService.findById(id), BandaGetResponseDto.class));
    }

    /**
     * Pesquisa bandas pelo nome.
     * @param nome trecho do nome a pesquisar
     * @return bandas correspondentes e HTTP 200
     */
    @Override
    @GetMapping(path = "/findbyname/{nome}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByNome(@PathVariable("nome") String nome) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(objectMapperUtil.mapAll(bandaService.findByNome(nome), BandaGetResponseDto.class));
    }
}
