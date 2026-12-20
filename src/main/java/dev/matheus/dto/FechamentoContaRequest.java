package dev.matheus.dto;

import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record FechamentoContaRequest(
        @PositiveOrZero(message = "A taxa de serviço não pode ser negativa")
        BigDecimal taxaServico,

        @PositiveOrZero(message = "O desconto não pode ser negativo")
        BigDecimal desconto
) {
}
