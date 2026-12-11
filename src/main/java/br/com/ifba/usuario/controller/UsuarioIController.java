package br.com.ifba.usuario.controller;

import br.com.ifba.usuario.dto.LoginPostRequestDto;
import br.com.ifba.usuario.dto.UsuarioPostRequestDto;
import br.com.ifba.usuario.dto.UsuarioPutRequestDto;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

/** Contrato REST para cadastro e autenticação de usuários. */
public interface UsuarioIController {
    ResponseEntity<?> cadastrar(UsuarioPostRequestDto dados);
    ResponseEntity<?> login(LoginPostRequestDto dados);
    ResponseEntity<?> findAll(Pageable pageable);
    ResponseEntity<?> findById(Long id);
    ResponseEntity<?> update(Long id, UsuarioPutRequestDto dados, Authentication auth);
    ResponseEntity<?> delete(Long id, Authentication auth);
}
