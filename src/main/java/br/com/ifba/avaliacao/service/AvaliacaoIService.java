package br.com.ifba.avaliacao.service;

import br.com.ifba.avaliacao.dto.AvaliacaoGetResponseDto;
import br.com.ifba.avaliacao.dto.AvaliacaoPostRequestDto;
import br.com.ifba.avaliacao.dto.AvaliacaoPutRequestDto;
import br.com.ifba.avaliacao.dto.VotoPostRequestDto;
import java.util.List;

/** Contrato de regras de negócio para avaliações e votos. */
public interface AvaliacaoIService {
    List<AvaliacaoGetResponseDto> listar(Long itemId);
    AvaliacaoGetResponseDto buscar(Long id);
    AvaliacaoGetResponseDto criar(AvaliacaoPostRequestDto dados, String email);
    AvaliacaoGetResponseDto atualizar(Long id, AvaliacaoPutRequestDto dados, String email);
    void excluir(Long id, String email);
    void votar(Long id, VotoPostRequestDto dados, String email);
    void removerVoto(Long id, String email);
}
