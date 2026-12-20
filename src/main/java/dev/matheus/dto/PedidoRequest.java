package dev.matheus.dto;

import jakarta.validation.constraints.NotNull;

public record PedidoRequest(
        @NotNull(message = "A mesa é obrigatória")
        Long mesaId,

        String observacao
) {
}