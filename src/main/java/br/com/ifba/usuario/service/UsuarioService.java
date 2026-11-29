package br.com.ifba.usuario.service;

import br.com.ifba.infrastructure.config.JwtService;
import br.com.ifba.usuario.dto.AuthDtos.AtualizarUsuario;
import br.com.ifba.usuario.dto.AuthDtos.Cadastro;
import br.com.ifba.usuario.dto.AuthDtos.Login;
import br.com.ifba.usuario.dto.AuthDtos.Token;
import br.com.ifba.usuario.dto.AuthDtos.UsuarioResposta;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Implementa cadastro, autenticação e operações de consulta de usuários. */
@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioService implements UsuarioIService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    @Override
    public UsuarioResposta cadastrar(Cadastro dados) {
        String email = dados.email().trim().toLowerCase();
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }
        Usuario usuario = usuarios.save(new Usuario(
                dados.nome().trim(), email, encoder.encode(dados.senha())));
        return resposta(usuario);
    }

    @Override
    public Token login(Login dados) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(dados.email().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas."));
        if (!encoder.matches(dados.senha(), usuario.getSenhaHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas.");
        }
        return new Token(jwt.issue(usuario.getEmail()), "Bearer");
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResposta> findAll() {
        return usuarios.findAll().stream().map(this::resposta).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResposta findById(Long id) {
        return resposta(buscar(id));
    }

    @Override
    public UsuarioResposta update(Long id, AtualizarUsuario dados) {
        Usuario usuario = buscar(id);
        String email = dados.email().trim().toLowerCase();
        if (usuarios.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }
        String senhaHash = dados.senha() == null
                ? usuario.getSenhaHash()
                : encoder.encode(dados.senha());
        usuario.atualizarDados(dados.nome().trim(), email, senhaHash);
        return resposta(usuarios.save(usuario));
    }

    @Override
    public void delete(Long id) {
        usuarios.delete(buscar(id));
    }

    private Usuario buscar(Long id) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O identificador do usuário é inválido.");
        }
        return usuarios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
    }

    private UsuarioResposta resposta(Usuario usuario) {
        return new UsuarioResposta(usuario.getId(), usuario.getNome(), usuario.getEmail());
    }
}
