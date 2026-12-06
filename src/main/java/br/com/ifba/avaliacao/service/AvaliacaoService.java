package br.com.ifba.avaliacao.service;

import br.com.ifba.avaliacao.dto.AvaliacaoGetResponseDto;
import br.com.ifba.avaliacao.dto.AvaliacaoPostRequestDto;
import br.com.ifba.avaliacao.dto.AvaliacaoPutRequestDto;
import br.com.ifba.avaliacao.dto.VotoPostRequestDto;
import br.com.ifba.avaliacao.entity.Avaliacao;
import br.com.ifba.avaliacao.entity.Voto;
import br.com.ifba.avaliacao.repository.AvaliacaoRepository;
import br.com.ifba.avaliacao.repository.VotoRepository;
import br.com.ifba.infrastructure.entity.ItemMusical;
import br.com.ifba.infrastructure.exception.ConflictException;
import br.com.ifba.infrastructure.exception.ForbiddenException;
import br.com.ifba.infrastructure.exception.NotFoundException;
import br.com.ifba.infrastructure.exception.UnauthorizedException;
import br.com.ifba.infrastructure.mapper.ObjectMapperUtil;
import br.com.ifba.infrastructure.repository.ItemMusicalRepository;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Implementa as regras de negócio de avaliações e votos. */
@Service
@RequiredArgsConstructor
public class AvaliacaoService implements AvaliacaoIService {

    private final AvaliacaoRepository avaliacoes;
    private final UsuarioRepository usuarios;
    private final ItemMusicalRepository itens;
    private final VotoRepository votos;
    private final ObjectMapperUtil objectMapperUtil;

    @Override
    @Transactional(readOnly = true)
    public List<AvaliacaoGetResponseDto> listar(Long itemId) {
        List<Avaliacao> lista = itemId == null
                ? avaliacoes.findAllByOrderByPublicadaEmDesc()
                : avaliacoes.findByItemIdOrderByPublicadaEmDesc(itemId);
        return lista.stream().map(this::resposta).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AvaliacaoGetResponseDto buscar(Long id) {
        return resposta(avaliacao(id));
    }

    @Override
    @Transactional
    public AvaliacaoGetResponseDto criar(AvaliacaoPostRequestDto dados, String email) {
        Usuario autor = usuario(email);
        ItemMusical item = itens.findById(dados.getItemId())
                .orElseThrow(() -> new NotFoundException("Item musical não encontrado"));
        return resposta(avaliacoes.save(new Avaliacao(dados.getTexto().trim(), autor, item)));
    }

    @Override
    @Transactional
    public AvaliacaoGetResponseDto atualizar(Long id, AvaliacaoPutRequestDto dados, String email) {
        Avaliacao avaliacao = avaliacao(id);
        autoriza(avaliacao, email);
        avaliacao.atualizar(dados.getTexto().trim());
        return resposta(avaliacao);
    }

    @Override
    @Transactional
    public void excluir(Long id, String email) {
        Avaliacao avaliacao = avaliacao(id);
        autoriza(avaliacao, email);
        // Os votos referenciam a avaliação: precisam ser removidos antes dela.
        votos.deleteAllByAvaliacaoId(id);
        avaliacoes.delete(avaliacao);
    }

    @Override
    @Transactional
    public void votar(Long id, VotoPostRequestDto dados, String email) {
        Avaliacao avaliacao = avaliacao(id);
        Usuario usuario = usuario(email);
        if (votos.findByUsuarioIdAndAvaliacaoId(usuario.getId(), id).isPresent()) {
            throw new ConflictException("Usuário já votou nesta avaliação");
        }
        votos.save(new Voto(usuario, avaliacao, dados.getUtil()));
    }

    @Override
    @Transactional
    public void removerVoto(Long id, String email) {
        Usuario usuario = usuario(email);
        Voto voto = votos.findByUsuarioIdAndAvaliacaoId(usuario.getId(), id)
                .orElseThrow(() -> new NotFoundException("Voto não encontrado"));
        votos.delete(voto);
    }

    /**
     * Monta o DTO de resposta. O ObjectMapperUtil copia id, texto e publicadaEm; os dados
     * do autor e do item e a contagem de votos são calculados aqui, pois não existem
     * com esse formato na entidade.
     */
    private AvaliacaoGetResponseDto resposta(Avaliacao avaliacao) {
        AvaliacaoGetResponseDto dto = objectMapperUtil.map(avaliacao, AvaliacaoGetResponseDto.class);
        dto.setAutorId(avaliacao.getAutor().getId());
        dto.setNomeAutor(avaliacao.getAutor().getNome());
        dto.setItemId(avaliacao.getItem().getId());
        dto.setTipoItem(avaliacao.getItem().getTipo());
        dto.setItemNome(avaliacao.getItem().getNome());
        dto.setVotosUteis(votos.countByAvaliacaoIdAndUtil(avaliacao.getId(), true));
        dto.setVotosNaoUteis(votos.countByAvaliacaoIdAndUtil(avaliacao.getId(), false));
        return dto;
    }

    private Avaliacao avaliacao(Long id) {
        return avaliacoes.findById(id)
                .orElseThrow(() -> new NotFoundException("Avaliação não encontrada"));
    }

    private Usuario usuario(String email) {
        return usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UnauthorizedException("Usuário autenticado não encontrado"));
    }

    /** Somente o autor pode alterar ou excluir a própria avaliação. */
    private void autoriza(Avaliacao avaliacao, String email) {
        if (!avaliacao.getAutor().getEmail().equalsIgnoreCase(email)) {
            throw new ForbiddenException("Somente o autor pode alterar esta avaliação");
        }
    }
}
