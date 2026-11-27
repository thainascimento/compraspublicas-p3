package br.com.fatec.compraspublicas.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Repository
public class ImportacaoRepository {
    private final JdbcTemplate jdbcTemplate;

    public ImportacaoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int inserirCompras(List<Object[]> lote) {
        if (lote.isEmpty()) return 0;
        String valores = String.join(",", Collections.nCopies(lote.size(),
                "(?,?,?,?,?,?,?,?,?,?,?,?)"));
        String sql = """
            INSERT INTO compras (numero_controle_pncp, orgao_publico, cnpj_orgao,
                modalidade, objeto_compra, data_publicacao, valor_estimado,
                valor_homologado, uf, municipio, situacao, excluida)
            VALUES
            """ + valores + " ON CONFLICT (numero_controle_pncp) DO NOTHING";
        List<Object> parametros = new ArrayList<>();
        for (Object[] registro : lote) Collections.addAll(parametros, registro);
        return jdbcTemplate.update(sql, parametros.toArray());
    }

    public Map<String, Long> buscarIdsCompras() {
        Map<String, Long> ids = new HashMap<>();
        jdbcTemplate.query("SELECT numero_controle_pncp, id FROM compras", rs -> {
            ids.put(rs.getString(1), rs.getLong(2));
        });
        return ids;
    }

    public int inserirResultados(List<Object[]> lote) {
        if (lote.isEmpty()) return 0;
        String valores = String.join(",", Collections.nCopies(lote.size(),
                "(?,?,?,?,?,?,?,?,?,?)"));
        String sql = """
            INSERT INTO resultados_itens (codigo_resultado, compra_id, numero_item,
                fornecedor, identificacao_fornecedor, quantidade, valor_unitario,
                valor_total, data_resultado, situacao)
            VALUES
            """ + valores + " ON CONFLICT (codigo_resultado) DO NOTHING";
        List<Object> parametros = new ArrayList<>();
        for (Object[] registro : lote) Collections.addAll(parametros, registro);
        return jdbcTemplate.update(sql, parametros.toArray());
    }

}
