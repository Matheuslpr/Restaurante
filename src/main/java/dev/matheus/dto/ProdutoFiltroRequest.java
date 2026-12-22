package dev.matheus.dto;

import java.math.BigDecimal;

public record ProdutoFiltroRequest(
        String nome,
        Long categoriaId,
        Boolean disponivel,
        BigDecimal precoMin,
        BigDecimal precoMax,
        Integer tempoPreparoMaximo
) {
}
