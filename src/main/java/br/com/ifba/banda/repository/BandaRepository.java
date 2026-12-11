package br.com.ifba.banda.repository;
import br.com.ifba.banda.entity.Banda;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BandaRepository extends JpaRepository<Banda, Long> {
    List<Banda> findByNomeContainingIgnoreCase(String nome);
    Page<Banda> findByNomeContainingIgnoreCase(String nome, Pageable pageable);
    boolean existsByNomeIgnoreCase(String nome);
    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
