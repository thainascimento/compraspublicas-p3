package br.com.fatec.compraspublicas.dto;

import java.math.BigDecimal;

public record FornecedorResponse(
    String fornecedor,
    Integer numeroItem,
    BigDecimal valorTotal
) {}
