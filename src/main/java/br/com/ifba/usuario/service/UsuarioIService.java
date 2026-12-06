package br.com.ifba.usuario.service;

import br.com.ifba.usuario.dto.LoginPostRequestDto;
import br.com.ifba.usuario.dto.TokenGetResponseDto;
import br.com.ifba.usuario.dto.UsuarioGetResponseDto;
import br.com.ifba.usuario.dto.UsuarioPostRequestDto;
import br.com.ifba.usuario.dto.UsuarioPutRequestDto;
import java.util.List;

/** Contrato de cadastro e autenticação de usuários. */
public interface UsuarioIService {
    UsuarioGetResponseDto cadastrar(UsuarioPostRequestDto dados);
    TokenGetResponseDto login(LoginPostRequestDto dados);
    List<UsuarioGetResponseDto> findAll();
    UsuarioGetResponseDto findById(Long id);
    UsuarioGetResponseDto update(Long id, UsuarioPutRequestDto dados, String emailAutenticado);
    void delete(Long id, String emailAutenticado);
}
