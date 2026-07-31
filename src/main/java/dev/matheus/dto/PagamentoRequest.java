package dev.matheus.dto;




public record PagamentoRequest(
        double valor,
        String formaPagamento
) {
}
