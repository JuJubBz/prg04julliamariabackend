package br.com.ifba.musica.service;

import br.com.ifba.musica.entity.Musica;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Contrato de regras de negócio para músicas. */
public interface MusicaIService {
    Page<Musica> findAll(String q, Pageable pageable);
    Musica save(Musica musica);
    Musica update(Long id, Musica musica);
    void delete(Long id);
    Musica findById(Long id);
    List<Musica> findByNome(String nome);
}
