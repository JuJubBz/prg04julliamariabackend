package br.com.ifba.banda.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.ConflictException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import br.com.ifba.banda.entity.Banda;
import br.com.ifba.banda.repository.BandaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor @Transactional
public class BandaService implements BandaIService {
    private final BandaRepository repository;
    @Override @Transactional(readOnly=true) public Page<Banda> findAll(String q, Pageable pageable) { return repository.findByNomeContainingIgnoreCase(q == null ? "" : q.trim(), pageable); }
    @Override public Banda save(Banda banda) {
        validar(banda);
        banda.setNome(banda.getNome().trim());
        if (repository.existsByNomeIgnoreCase(banda.getNome())) {
            throw new ConflictException("Já existe uma banda com esse nome.");
        }
        return repository.save(banda);
    }
    @Override public Banda update(Long id, Banda banda) {
        validar(banda);
        Banda atual = findById(id);
        String nome = banda.getNome().trim();
        if (repository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new ConflictException("Já existe uma banda com esse nome.");
        }
        atual.atualizarDados(nome, null, banda.getDescricao());
        return repository.save(atual);
    }
    @Override public void delete(Long id) { repository.delete(findById(id)); }
    @Override @Transactional(readOnly=true) public Banda findById(Long id) {
        validarId(id); return repository.findById(id).orElseThrow(() -> new NotFoundException("Banda não encontrada."));
    }
    @Override @Transactional(readOnly=true) public List<Banda> findByNome(String nome) {
        if (nome == null || nome.isBlank()) throw new BusinessException("Informe o nome da banda.");
        return repository.findByNomeContainingIgnoreCase(nome.trim());
    }
    private void validar(Banda banda) {
        if (banda == null || banda.getNome() == null || banda.getNome().isBlank()) throw new BusinessException("O nome da banda é obrigatório.");
        if (banda.getNome().length() > 180 || (banda.getDescricao() != null && banda.getDescricao().length() > 1000)) {
            throw new BusinessException("Os dados da banda excedem o tamanho permitido.");
        }
    }
    private void validarId(Long id) {
        if (id == null || id <= 0) throw new BusinessException("O identificador da banda é inválido.");
    }
}
