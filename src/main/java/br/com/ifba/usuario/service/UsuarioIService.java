package br.com.ifba.usuario.service;

import br.com.ifba.usuario.dto.AuthDtos.Cadastro;
import br.com.ifba.usuario.dto.AuthDtos.AtualizarUsuario;
import br.com.ifba.usuario.dto.AuthDtos.Login;
import br.com.ifba.usuario.dto.AuthDtos.Token;
import br.com.ifba.usuario.dto.AuthDtos.UsuarioResposta;
import java.util.List;

/** Contrato de cadastro e autenticação de usuários. */
public interface UsuarioIService {
    UsuarioResposta cadastrar(Cadastro dados);
    Token login(Login dados);
    List<UsuarioResposta> findAll();
    UsuarioResposta findById(Long id);
    UsuarioResposta update(Long id, AtualizarUsuario dados);
    void delete(Long id);
}
