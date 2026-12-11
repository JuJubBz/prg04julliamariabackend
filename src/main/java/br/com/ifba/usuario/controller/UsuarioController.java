package br.com.ifba.usuario.controller;

import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.usuario.dto.LoginPostRequestDto;
import br.com.ifba.usuario.dto.UsuarioGetResponseDto;
import br.com.ifba.usuario.dto.UsuarioPostRequestDto;
import br.com.ifba.usuario.dto.UsuarioPutRequestDto;
import br.com.ifba.usuario.service.UsuarioIService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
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
import org.springframework.web.bind.annotation.RestController;

/** Endpoints REST de cadastro, autenticação e administração de usuários. */
@RestController
@RequestMapping
@RequiredArgsConstructor
public class UsuarioController implements UsuarioIController {
    private final UsuarioIService usuarioService;
    private final ObjectMapperUtil objectMapperUtil;

    /**
     * Cadastra um usuário.
     * @param dados nome, e-mail e senha do usuário
     * @return dados públicos do usuário e HTTP 201
     */
    @Override
    @PostMapping(path = "/api/auth/cadastro", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> cadastrar(@Valid @RequestBody UsuarioPostRequestDto dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.cadastrar(dados));
    }

    /**
     * Autentica um usuário.
     * @param dados credenciais de acesso
     * @return token Bearer e HTTP 200
     */
    @Override
    @PostMapping(path = "/api/auth/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> login(@Valid @RequestBody LoginPostRequestDto dados) {
        return ResponseEntity.status(HttpStatus.OK).body(usuarioService.login(dados));
    }

    /**
     * Lista os usuários cadastrados, página por página.
     * @param pageable página, tamanho e ordenação (ex.: ?page=0&size=10&sort=nome)
     * @return página com os dados públicos dos usuários e HTTP 200
     */
    @Override
    @GetMapping(path = "/api/usuarios/findall", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findAll(Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(usuarioService.findAll(pageable).map(c -> objectMapperUtil.map(c, UsuarioGetResponseDto.class)));
    }

    /**
     * Busca usuário pelo identificador.
     * @param id identificador do usuário
     * @return dados públicos do usuário e HTTP 200
     */
    @Override
    @GetMapping(path = "/api/usuarios/findbyid/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(usuarioService.findById(id));
    }

    /**
     * Atualiza usuário e, se informada, criptografa a nova senha.
     * @param id identificador do usuário
     * @param dados novos dados do usuário
     * @param auth identidade autenticada pelo token (só pode alterar a própria conta)
     * @return dados públicos do usuário atualizado e HTTP 200
     */
    @Override
    @PutMapping(path = "/api/usuarios/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@PathVariable("id") Long id, @Valid @RequestBody UsuarioPutRequestDto dados, Authentication auth) {
        return ResponseEntity.status(HttpStatus.OK).body(usuarioService.update(id, dados, auth.getName()));
    }

    /**
     * Exclui usuário.
     * @param id identificador do usuário
     * @param auth identidade autenticada pelo token (só pode excluir a própria conta)
     * @return resposta sem conteúdo e HTTP 204
     */
    @Override
    @DeleteMapping(path = "/api/usuarios/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id, Authentication auth) {
        usuarioService.delete(id, auth.getName());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
