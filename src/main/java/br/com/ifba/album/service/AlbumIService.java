package br.com.ifba.album.service;

import br.com.ifba.album.entity.Album;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Define as operações de negócio disponíveis para o módulo de álbuns. */
public interface AlbumIService {
    Album save(Album album);
    Page<Album> findAll(String q, Pageable pageable);
    Album update(Long id, Album album);
    void delete(Long id);
    Album findById(Long id);
    List<Album> findByNome(String nome);
}
