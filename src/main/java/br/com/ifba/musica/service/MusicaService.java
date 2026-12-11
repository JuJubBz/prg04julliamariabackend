package br.com.ifba.musica.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.ConflictException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import br.com.ifba.musica.entity.Musica;
import br.com.ifba.musica.repository.MusicaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor @Transactional
public class MusicaService implements MusicaIService {
    private final MusicaRepository repository;
    @Override @Transactional(readOnly=true) public Page<Musica> findAll(String q, Pageable pageable) { return repository.findByNomeContainingIgnoreCase(q == null ? "" : q.trim(), pageable); }
    @Override public Musica save(Musica musica) {
        validar(musica);
        musica.setNome(musica.getNome().trim());
        if (repository.existsByNomeIgnoreCase(musica.getNome())) {
            throw new ConflictException("Já existe uma música com esse nome.");
        }
        return repository.save(musica);
    }
    @Override public Musica update(Long id, Musica musica) {
        validar(musica);
        Musica atual = findById(id);
        String nome = musica.getNome().trim();
        if (repository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new ConflictException("Já existe uma música com esse nome.");
        }
        atual.atualizarDados(nome, musica.getArtista(), musica.getDescricao());
        return repository.save(atual);
    }
    @Override public void delete(Long id) { repository.delete(findById(id)); }
    @Override @Transactional(readOnly=true) public Musica findById(Long id) {
        validarId(id); return repository.findById(id).orElseThrow(() -> new NotFoundException("Música não encontrada."));
    }
    @Override @Transactional(readOnly=true) public List<Musica> findByNome(String nome) {
        if (nome == null || nome.isBlank()) throw new BusinessException("Informe o nome da música.");
        return repository.findByNomeContainingIgnoreCase(nome.trim());
    }
    private void validar(Musica musica) {
        if (musica == null || musica.getNome() == null || musica.getNome().isBlank()) throw new BusinessException("O nome da música é obrigatório.");
        if (musica.getNome().length() > 180
                || (musica.getArtista() != null && musica.getArtista().length() > 180)
                || (musica.getDescricao() != null && musica.getDescricao().length() > 1000)) {
            throw new BusinessException("Os dados da música excedem o tamanho permitido.");
        }
    }
    private void validarId(Long id) {
        if (id == null || id <= 0) throw new BusinessException("O identificador da música é inválido.");
    }
}
