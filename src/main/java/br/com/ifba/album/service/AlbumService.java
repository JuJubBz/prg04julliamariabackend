package br.com.ifba.album.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.ConflictException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import br.com.ifba.album.entity.Album;
import br.com.ifba.album.repository.AlbumRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Implementa as regras de negócio do módulo de álbuns. */
@Service
@RequiredArgsConstructor
@Transactional
public class AlbumService implements AlbumIService {
    private final AlbumRepository albumRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<Album> findAll(String q, Pageable pageable) {
        return albumRepository.findByNomeContainingIgnoreCase(q == null ? "" : q.trim(), pageable);
    }

    @Override
    public Album save(Album album) {
        validar(album);
        album.setNome(album.getNome().trim());
        if (albumRepository.existsByNomeIgnoreCase(album.getNome())) {
            throw new ConflictException("Já existe um álbum com esse nome.");
        }
        return albumRepository.save(album);
    }

    @Override
    public Album update(Long id, Album album) {
        if (album == null) {
            throw new BusinessException("Os dados do álbum são obrigatórios.");
        }
        Album existente = findById(id);
        validar(album);
        String nome = album.getNome().trim();
        if (albumRepository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new ConflictException("Já existe um álbum com esse nome.");
        }
        existente.atualizarDados(nome, album.getArtista(), album.getDescricao());
        return albumRepository.save(existente);
    }

    @Override
    public void delete(Long id) {
        albumRepository.delete(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Album findById(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("O identificador do álbum é inválido.");
        }
        return albumRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Álbum não encontrado."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Album> findByNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new BusinessException("Informe um nome para pesquisar.");
        }
        return albumRepository.findByNomeContainingIgnoreCase(nome.trim());
    }

    private void validar(Album album) {
        if (album == null || album.getNome() == null || album.getNome().isBlank()) {
            throw new BusinessException("O nome do álbum é obrigatório.");
        }
        if (album.getNome().length() > 180
                || (album.getArtista() != null && album.getArtista().length() > 180)
                || (album.getDescricao() != null && album.getDescricao().length() > 1000)) {
            throw new BusinessException("Os dados do álbum excedem o tamanho permitido.");
        }
    }
}
