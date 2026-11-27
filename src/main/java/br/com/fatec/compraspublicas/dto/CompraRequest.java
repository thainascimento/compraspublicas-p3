package br.com.fatec.compraspublicas.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CompraRequest(

    @NotBlank
    @Size(max = 80)
    String numeroControlePncp,

    @NotBlank
    @Size(max = 500)
    String orgaoPublico,

    @Size(max = 20)
    String cnpjOrgao,

    @NotBlank
    @Size(max = 150)
    String modalidade,

    String objetoCompra,

    @NotNull
    LocalDateTime dataPublicacao,

    @PositiveOrZero
    @Digits(integer = 20, fraction = 8)
    BigDecimal valorEstimado,

    @PositiveOrZero
    @Digits(integer = 20, fraction = 8)
    BigDecimal valorHomologado,

    @Size(max = 2)
    String uf,

    @Size(max = 200)
    String municipio,

    @Size(max = 150)
    String situacao,

    boolean excluida

) {}
