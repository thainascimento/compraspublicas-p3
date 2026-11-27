package br.com.fatec.compraspublicas.specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import br.com.fatec.compraspublicas.model.Compra;
import br.com.fatec.compraspublicas.model.ResultadoItem;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

public class CompraSpecification {

    public static Specification<Compra> filtrar(
            String orgaoPublico,
            LocalDate dataInicio,
            LocalDate dataFim,
            String modalidade,
            BigDecimal valorMin,
            BigDecimal valorMax,
            String fornecedor) {

        return (root, query, cb) -> {

            List<Predicate> filtros = new ArrayList<>();

            // Filtro 1 - Orgao publico
            if (orgaoPublico != null && !orgaoPublico.isBlank()) {

                filtros.add(cb.like(
                    cb.lower(root.get("orgaoPublico")),
                    "%" + orgaoPublico.trim()
                        .toLowerCase(Locale.ROOT) + "%"
                ));
            }

            // Filtro 2 - Periodo
            if (dataInicio != null) {

                filtros.add(cb.greaterThanOrEqualTo(
                    root.get("dataPublicacao"),
                    dataInicio.atStartOfDay()
                ));
            }

            if (dataFim != null) {

                filtros.add(cb.lessThan(
                    root.get("dataPublicacao"),
                    dataFim.plusDays(1).atStartOfDay()
                ));
            }

            // Filtro 3 - Modalidade
            if (modalidade != null && !modalidade.isBlank()) {

                filtros.add(cb.equal(
                    cb.lower(root.get("modalidade")),
                    modalidade.trim().toLowerCase(Locale.ROOT)
                ));
            }

            // Filtro 4 - Faixa de valores
            if (valorMin != null) {

                filtros.add(cb.greaterThanOrEqualTo(
                    root.get("valorHomologado"),
                    valorMin
                ));
            }

            if (valorMax != null) {

                filtros.add(cb.lessThanOrEqualTo(
                    root.get("valorHomologado"),
                    valorMax
                ));
            }

            // Filtro 5 - Fornecedor
            if (fornecedor != null && !fornecedor.isBlank()) {

                Subquery<Long> subquery =
                    query.subquery(Long.class);

                Root<ResultadoItem> resultado =
                    subquery.from(ResultadoItem.class);

                subquery.select(resultado.get("id"));

                subquery.where(
                    cb.equal(resultado.get("compra"), root),

                    cb.like(
                        cb.lower(resultado.get("fornecedor")),
                        "%" + fornecedor.trim()
                            .toLowerCase(Locale.ROOT) + "%"
                    )
                );

                filtros.add(cb.exists(subquery));
            }

            return cb.and(
                filtros.toArray(new Predicate[0])
            );
        };
    }
}
