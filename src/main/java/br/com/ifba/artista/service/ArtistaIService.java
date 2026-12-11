package br.com.ifba.artista.service;

import br.com.ifba.artista.entity.Artista;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Contrato de regras de negócio para artistas. */
public interface ArtistaIService {
    Page<Artista> findAll(String q, Pageable pageable);
    Artista save(Artista artista);
    Artista update(Long id, Artista artista);
    void delete(Long id);
    Artista findById(Long id);
    List<Artista> findByNome(String nome);
}
