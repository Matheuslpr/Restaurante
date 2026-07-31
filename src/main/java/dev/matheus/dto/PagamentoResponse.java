package dev.matheus.dto;

public record PagamentoResponse(
        String status,
        String codigoTransacao
) {
}
