package br.com.fatec.compraspublicas.repository;
import br.com.fatec.compraspublicas.model.Compra;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import java.util.*;
@Repository
public interface CompraRepository extends JpaRepository<Compra, Long>, JpaSpecificationExecutor<Compra> {
    Optional<Compra> findByNumeroControlePncp(String numeroControlePncp);
    boolean existsByNumeroControlePncp(String numeroControlePncp);
    @Query("SELECT c.orgaoPublico, SUM(c.valorHomologado) FROM Compra c WHERE c.excluida = false AND c.valorHomologado IS NOT NULL GROUP BY c.orgaoPublico ORDER BY SUM(c.valorHomologado) DESC")
    List<Object[]> valorTotalPorOrgao();
    @Query("SELECT c.modalidade, COUNT(c) FROM Compra c WHERE c.excluida = false GROUP BY c.modalidade ORDER BY COUNT(c) DESC")
    List<Object[]> quantidadePorModalidade();
    @Query(value="SELECT TO_CHAR(data_publicacao, 'YYYY-MM'), SUM(valor_homologado) FROM compras WHERE excluida = false AND valor_homologado IS NOT NULL GROUP BY TO_CHAR(data_publicacao, 'YYYY-MM') ORDER BY TO_CHAR(data_publicacao, 'YYYY-MM')", nativeQuery=true)
    List<Object[]> evolucaoMensal();
}
