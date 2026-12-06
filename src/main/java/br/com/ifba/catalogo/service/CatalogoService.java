package br.com.ifba.catalogo.service;

import br.com.ifba.infrastructure.exception.BusinessException;
import br.com.ifba.infrastructure.exception.ConflictException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import br.com.ifba.catalogo.dto.ItemGetResponseDto;
import br.com.ifba.catalogo.dto.ItemPostRequestDto;
import br.com.ifba.catalogo.dto.ItemPutRequestDto;
import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.album.entity.Album;
import br.com.ifba.artista.entity.Artista;
import br.com.ifba.banda.entity.Banda;
import br.com.ifba.infrastructure.entity.ItemMusical;
import br.com.ifba.infrastructure.entity.TipoItem;
import br.com.ifba.infrastructure.repository.ItemMusicalRepository;
import br.com.ifba.musica.entity.Musica;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CatalogoService implements CatalogoIService {
    private final ItemMusicalRepository itens;
    private final ObjectMapperUtil objectMapperUtil;
    @Override @Transactional(readOnly=true)
    public List<ItemGetResponseDto> pesquisar(TipoItem tipo, String q) {
        String termo=q==null?"":q.trim();
        List<ItemMusical> resultado=itens.findByNomeContainingIgnoreCase(termo).stream()
                .filter(item -> tipo == null || item.getTipo() == tipo).toList();
        return objectMapperUtil.mapAll(resultado, ItemGetResponseDto.class);
    }
    @Override
    @Transactional
    public ItemGetResponseDto criar(ItemPostRequestDto dados) {
        String nome=dados.getNome().trim();
        boolean duplicado = itens.findByNomeContainingIgnoreCase(nome).stream()
                .anyMatch(item -> item.getTipo() == dados.getTipo() && item.getNome().equalsIgnoreCase(nome));
        if (duplicado) {
            throw new ConflictException("Já existe um item desse tipo com esse nome.");
        }
        ItemMusical item=switch (dados.getTipo()) {
            case ALBUM -> new Album(nome,dados.getArtista(),dados.getDescricao());
            case ARTISTA -> new Artista(nome,dados.getDescricao());
            case BANDA -> new Banda(nome,dados.getDescricao());
            case MUSICA -> new Musica(nome,dados.getArtista(),dados.getDescricao());
        };
        return objectMapperUtil.map(itens.save(item), ItemGetResponseDto.class);
    }

    @Override
    @Transactional(readOnly = true)
    public ItemGetResponseDto buscar(Long id) {
        return objectMapperUtil.map(buscarItem(id), ItemGetResponseDto.class);
    }

    @Override
    @Transactional
    public ItemGetResponseDto atualizar(Long id, ItemPutRequestDto dados) {
        ItemMusical item = buscarItem(id);
        String nome = dados.getNome().trim();
        boolean duplicado = itens.findByNomeContainingIgnoreCase(nome).stream()
                .anyMatch(outro -> !outro.getId().equals(id)
                        && outro.getTipo() == item.getTipo()
                        && outro.getNome().equalsIgnoreCase(nome));
        if (duplicado) {
            throw new ConflictException("Já existe um item desse tipo com esse nome.");
        }
        item.atualizarDados(nome, dados.getArtista(), dados.getDescricao());
        return objectMapperUtil.map(itens.save(item), ItemGetResponseDto.class);
    }

    @Override
    @Transactional
    public void excluir(Long id) {
        itens.delete(buscarItem(id));
    }

    private ItemMusical buscarItem(Long id) {
        if (id == null || id <= 0) {
            throw new BusinessException("O identificador do item é inválido.");
        }
        return itens.findById(id)
                .orElseThrow(() -> new NotFoundException("Item musical não encontrado."));
    }
}
