package br.com.fatec.compraspublicas.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.fatec.compraspublicas.dto.CompraRequest;
import br.com.fatec.compraspublicas.dto.FornecedorResponse;
import br.com.fatec.compraspublicas.model.Compra;
import br.com.fatec.compraspublicas.service.CompraService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/compras")
public class CompraController {

    private final CompraService service;

    public CompraController(CompraService service) {
        this.service = service;
    }

    // Listar compras com filtros
    @GetMapping
    public Map<String, Object> listar(

        @RequestParam(defaultValue = "0")
        int pagina,

        @RequestParam(defaultValue = "20")
        int tamanho,

        @RequestParam(required = false)
        String orgaoPublico,

        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate dataInicio,

        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate dataFim,

        @RequestParam(required = false)
        String modalidade,

        @RequestParam(required = false)
        BigDecimal valorMin,

        @RequestParam(required = false)
        BigDecimal valorMax,

        @RequestParam(required = false)
        String fornecedor

    ) {

        Page<Compra> resultado = service.listar(
            pagina,
            tamanho,
            orgaoPublico,
            dataInicio,
            dataFim,
            modalidade,
            valorMin,
            valorMax,
            fornecedor
        );

        return Map.of(
            "content", resultado.getContent(),
            "totalElements", resultado.getTotalElements(),
            "totalPages", resultado.getTotalPages(),
            "number", resultado.getNumber(),
            "size", resultado.getSize()
        );
    }

    // Consultar compra
    @GetMapping("/{id}")
    public Compra buscar(@PathVariable Long id) {

        return service.buscar(id);
    }

    // Cadastrar compra
    @PostMapping
    public ResponseEntity<Compra> criar(
            @Valid @RequestBody CompraRequest dados) {

        return ResponseEntity.status(201)
            .body(service.criar(dados));
    }

    // Atualizar compra
    @PutMapping("/{id}")
    public Compra atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CompraRequest dados) {

        return service.atualizar(id, dados);
    }

    // Excluir compra
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> excluir(
            @PathVariable Long id) {

        service.excluir(id);

        return ResponseEntity.ok(
            Map.of("mensagem",
                "Compra excluida com sucesso."));
    }

    // Consultar fornecedores
    @GetMapping("/{id}/fornecedores")
    public List<FornecedorResponse> fornecedores(
            @PathVariable Long id) {

        return service.fornecedores(id);
    }
}
