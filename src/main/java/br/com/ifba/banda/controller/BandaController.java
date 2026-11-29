package br.com.ifba.banda.controller;

import br.com.ifba.banda.entity.Banda;
import br.com.ifba.banda.service.BandaIService;
import br.com.ifba.catalogo.dto.ItemDtos.Resposta;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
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

    /**
     * Lista bandas e aplica o filtro opcional por nome.
     * @param q trecho opcional do nome
     * @return bandas encontradas e HTTP 200
     */
    @Override
    @GetMapping(path = {"", "/findall"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll(@RequestParam(name = "q", required = false) String q) {
        List<Resposta> resposta = bandaService.findAll(q).stream().map(Resposta::de).toList();
        return ResponseEntity.status(HttpStatus.OK).body(resposta);
    }

    /**
     * Cadastra uma banda.
     * @param banda dados da banda
     * @return banda criada e HTTP 201
     */
    @Override
    @PostMapping(path = "/save", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@Valid @RequestBody Banda banda) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Resposta.de(bandaService.save(banda)));
    }

    /**
     * Atualiza uma banda existente.
     * @param id identificador da banda
     * @param banda novos dados da banda
     * @return banda atualizada e HTTP 200
     */
    @Override
    @PutMapping(path = "/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@PathVariable("id") Long id, @Valid @RequestBody Banda banda) {
        return ResponseEntity.status(HttpStatus.OK).body(Resposta.de(bandaService.update(id, banda)));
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
        return ResponseEntity.status(HttpStatus.OK).body(Resposta.de(bandaService.findById(id)));
    }

    /**
     * Pesquisa bandas pelo nome.
     * @param nome trecho do nome a pesquisar
     * @return bandas correspondentes e HTTP 200
     */
    @Override
    @GetMapping(path = "/findbyname/{nome}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findByNome(@PathVariable("nome") String nome) {
        List<Resposta> resposta = bandaService.findByNome(nome).stream().map(Resposta::de).toList();
        return ResponseEntity.status(HttpStatus.OK).body(resposta);
    }
}
