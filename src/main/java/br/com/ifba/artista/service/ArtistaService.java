package br.com.ifba.artista.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.ConflictException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import br.com.ifba.artista.entity.Artista;
import br.com.ifba.artista.repository.ArtistaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor @Transactional
public class ArtistaService implements ArtistaIService {
    private final ArtistaRepository repository;
    @Override @Transactional(readOnly=true) public Page<Artista> findAll(String q, Pageable pageable) { return repository.findByNomeContainingIgnoreCase(q == null ? "" : q.trim(), pageable); }
    @Override public Artista save(Artista artista) {
        validar(artista);
        artista.setNome(artista.getNome().trim());
        if (repository.existsByNomeIgnoreCase(artista.getNome())) {
            throw new ConflictException("Já existe um artista com esse nome.");
        }
        return repository.save(artista);
    }
    @Override public Artista update(Long id, Artista artista) {
        validar(artista);
        Artista atual = findById(id);
        String nome = artista.getNome().trim();
        if (repository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new ConflictException("Já existe um artista com esse nome.");
        }
        atual.atualizarDados(nome, null, artista.getDescricao());
        return repository.save(atual);
    }
    @Override public void delete(Long id) { repository.delete(findById(id)); }
    @Override @Transactional(readOnly=true) public Artista findById(Long id) {
        validarId(id); return repository.findById(id).orElseThrow(() -> new NotFoundException("Artista não encontrado."));
    }
    @Override @Transactional(readOnly=true) public List<Artista> findByNome(String nome) {
        if (nome == null || nome.isBlank()) throw new BusinessException("Informe o nome do artista.");
        return repository.findByNomeContainingIgnoreCase(nome.trim());
    }
    private void validar(Artista artista) {
        if (artista == null || artista.getNome() == null || artista.getNome().isBlank()) throw new BusinessException("O nome do artista é obrigatório.");
        if (artista.getNome().length() > 180 || (artista.getDescricao() != null && artista.getDescricao().length() > 1000)) {
            throw new BusinessException("Os dados do artista excedem o tamanho permitido.");
        }
    }
    private void validarId(Long id) {
        if (id == null || id <= 0) throw new BusinessException("O identificador do artista é inválido.");
    }
}
