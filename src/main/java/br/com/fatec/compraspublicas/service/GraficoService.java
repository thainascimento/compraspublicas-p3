package br.com.fatec.compraspublicas.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.fatec.compraspublicas.dto.GraficoResponse;
import br.com.fatec.compraspublicas.repository.CompraRepository;

@Service
@Transactional(readOnly = true)
public class GraficoService {

    private final CompraRepository compraRepository;

    public GraficoService(CompraRepository compraRepository) {
        this.compraRepository = compraRepository;
    }

    // Grafico 1 - Valor total por orgao publico
    public List<GraficoResponse> valorPorOrgao() {

        return converter(
                compraRepository.valorTotalPorOrgao());
    }

    // Grafico 2 - Quantidade por modalidade
    public List<GraficoResponse> quantidadePorModalidade() {

        return converter(
                compraRepository.quantidadePorModalidade());
    }

    // Grafico 3 - Evolucao mensal
    public List<GraficoResponse> evolucaoMensal() {

        return converter(
                compraRepository.evolucaoMensal());
    }

    // Converter resultados das consultas
    private List<GraficoResponse> converter(
            List<Object[]> resultados) {

        return resultados.stream()
                .map(registro -> new GraficoResponse(
                        String.valueOf(registro[0]),
                        (Number) registro[1]
                ))
                .toList();
    }
}
