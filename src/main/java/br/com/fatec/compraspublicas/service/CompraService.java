package br.com.fatec.compraspublicas.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.fatec.compraspublicas.dto.CompraRequest;
import br.com.fatec.compraspublicas.dto.FornecedorResponse;
import br.com.fatec.compraspublicas.model.Compra;
import br.com.fatec.compraspublicas.repository.CompraRepository;
import br.com.fatec.compraspublicas.repository.ResultadoItemRepository;
import br.com.fatec.compraspublicas.specification.CompraSpecification;

@Service
public class CompraService {

    private final CompraRepository compras;
    private final ResultadoItemRepository resultados;

    public CompraService(
            CompraRepository compras,
            ResultadoItemRepository resultados) {

        this.compras = compras;
        this.resultados = resultados;
    }

    // READ - Listar compras com filtros
    @Transactional(readOnly = true)
    public Page<Compra> listar(
            int pagina,
            int tamanho,
            String orgaoPublico,
            LocalDate dataInicio,
            LocalDate dataFim,
            String modalidade,
            BigDecimal valorMin,
            BigDecimal valorMax,
            String fornecedor) {

        if (pagina < 0 || tamanho < 1 || tamanho > 100) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Paginacao invalida.");
        }

        if (dataInicio != null && dataFim != null
                && dataInicio.isAfter(dataFim)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Data inicial maior que a data final.");
        }

        if ((valorMin != null && valorMin.signum() < 0)
                || (valorMax != null && valorMax.signum() < 0)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Os valores nao podem ser negativos.");
        }

        if (valorMin != null && valorMax != null
                && valorMin.compareTo(valorMax) > 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Valor minimo maior que o valor maximo.");
        }

        Specification<Compra> filtros =
            CompraSpecification.filtrar(
                orgaoPublico,
                dataInicio,
                dataFim,
                modalidade,
                valorMin,
                valorMax,
                fornecedor
            );

        return compras.findAll(
            filtros,
            PageRequest.of(
                pagina,
                tamanho,
                Sort.by("id")
            )
        );
    }

    // READ - Buscar compra pelo ID
    @Transactional(readOnly = true)
    public Compra buscar(Long id) {

        return compras.findById(id).orElseThrow(
            () -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Compra nao encontrada."));
    }

    // CREATE
    @Transactional
    public Compra criar(CompraRequest dados) {

        Compra compra = new Compra();

        preencher(compra, dados);

        return compras.saveAndFlush(compra);
    }

    // UPDATE
    @Transactional
    public Compra atualizar(Long id, CompraRequest dados) {

        Compra compra = buscar(id);

        preencher(compra, dados);

        return compras.saveAndFlush(compra);
    }

    // DELETE
    @Transactional
    public void excluir(Long id) {

        Compra compra = buscar(id);

        resultados.deleteByCompraId(id);
        resultados.flush();

        compras.delete(compra);
        compras.flush();
    }

    private void preencher(
            Compra compra, CompraRequest dados) {

        String numero = dados.numeroControlePncp().trim();

        compras.findByNumeroControlePncp(numero)
            .ifPresent(existente -> {

                if (!Objects.equals(
                        existente.getId(), compra.getId())) {

                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Numero PNCP ja cadastrado.");
                }
            });

        compra.setNumeroControlePncp(numero);
        compra.setOrgaoPublico(dados.orgaoPublico().trim());
        compra.setCnpjOrgao(dados.cnpjOrgao());
        compra.setModalidade(dados.modalidade().trim());
        compra.setObjetoCompra(dados.objetoCompra());
        compra.setDataPublicacao(dados.dataPublicacao());
        compra.setValorEstimado(dados.valorEstimado());
        compra.setValorHomologado(dados.valorHomologado());
        compra.setUf(dados.uf());
        compra.setMunicipio(dados.municipio());
        compra.setSituacao(dados.situacao());
        compra.setExcluida(dados.excluida());
    }

    // Consultar fornecedores
    @Transactional(readOnly = true)
    public List<FornecedorResponse> fornecedores(Long id) {

        buscar(id);

        return resultados.findByCompraId(id)
            .stream()
            .map(resultado -> new FornecedorResponse(
                resultado.getFornecedor(),
                resultado.getNumeroItem(),
                resultado.getValorTotal()
            ))
            .toList();
    }
}
