package br.com.ifba.banda.service;

import br.com.ifba.banda.entity.Banda;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Contrato de regras de negócio para bandas. */
public interface BandaIService {
    Page<Banda> findAll(String q, Pageable pageable);
    Banda save(Banda banda);
    Banda update(Long id, Banda banda);
    void delete(Long id);
    Banda findById(Long id);
    List<Banda> findByNome(String nome);
}
