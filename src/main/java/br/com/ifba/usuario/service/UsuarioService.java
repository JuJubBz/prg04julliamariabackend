package br.com.ifba.usuario.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.ConflictException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import br.com.ifba.infrastructure.exception.UnauthorizedException;
import br.com.ifba.infrastructure.config.JwtService;
import br.com.ifba.infrastructure.exception.ForbiddenException;
import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.usuario.dto.LoginPostRequestDto;
import br.com.ifba.usuario.dto.TokenGetResponseDto;
import br.com.ifba.usuario.dto.UsuarioGetResponseDto;
import br.com.ifba.usuario.dto.UsuarioPostRequestDto;
import br.com.ifba.usuario.dto.UsuarioPutRequestDto;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Implementa cadastro, autenticação e operações de consulta de usuários. */
@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioService implements UsuarioIService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final ObjectMapperUtil objectMapperUtil;

    @Override
    public UsuarioGetResponseDto cadastrar(UsuarioPostRequestDto dados) {
        String email = dados.getEmail().trim().toLowerCase();
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("E-mail já cadastrado.");
        }
        Usuario usuario = usuarios.save(new Usuario(
                dados.getNome().trim(), email, encoder.encode(dados.getSenha())));
        return resposta(usuario);
    }

    @Override
    public TokenGetResponseDto login(LoginPostRequestDto dados) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(dados.getEmail().trim())
                .orElseThrow(() -> new UnauthorizedException("Credenciais inválidas."));
        if (!encoder.matches(dados.getSenha(), usuario.getSenhaHash())) {
            throw new UnauthorizedException("Credenciais inválidas.");
        }
        return new TokenGetResponseDto(jwt.issue(usuario.getEmail()), "Bearer");
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Usuario> findAll(Pageable pageable) {
        return usuarios.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioGetResponseDto findById(Long id) {
        return resposta(buscar(id));
    }

    @Override
    public UsuarioGetResponseDto update(Long id, UsuarioPutRequestDto dados, String emailAutenticado) {
        Usuario usuario = buscar(id);
        autoriza(usuario, emailAutenticado);
        String email = dados.getEmail().trim().toLowerCase();
        if (usuarios.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("E-mail já cadastrado.");
        }
        String senhaHash = dados.getSenha() == null
                ? usuario.getSenhaHash()
                : encoder.encode(dados.getSenha());
        usuario.atualizarDados(dados.getNome().trim(), email, senhaHash);
        return resposta(usuarios.save(usuario));
    }

    @Override
    public void delete(Long id, String emailAutenticado) {
        Usuario usuario = buscar(id);
        autoriza(usuario, emailAutenticado);
        usuarios.delete(usuario);
    }

    private Usuario buscar(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("O identificador do usuário é inválido.");
        }
        return usuarios.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado."));
    }

    /**
     * Cada usuário só pode alterar ou excluir a própria conta. A checagem vem depois da
     * busca, então um ID inexistente continua respondendo 404.
     */
    private void autoriza(Usuario usuario, String emailAutenticado) {
        if (emailAutenticado == null || !usuario.getEmail().equalsIgnoreCase(emailAutenticado)) {
            throw new ForbiddenException("Você só pode alterar ou excluir a própria conta.");
        }
    }

    private UsuarioGetResponseDto resposta(Usuario usuario) {
        return objectMapperUtil.map(usuario, UsuarioGetResponseDto.class);
    }
}
