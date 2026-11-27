package br.com.fatec.compraspublicas.repository;
import br.com.fatec.compraspublicas.model.ResultadoItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface ResultadoItemRepository extends JpaRepository<ResultadoItem, Long> {
    boolean existsByCodigoResultado(String codigoResultado);
    List<ResultadoItem> findByCompraId(Long compraId);
    List<ResultadoItem> findByFornecedorContainingIgnoreCase(String fornecedor);
    void deleteByCompraId(Long compraId);
}
