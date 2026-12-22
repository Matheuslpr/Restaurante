package dev.matheus.dto;

import dev.matheus.model.enums.StatusPedido;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record PedidoFiltroRequest(
        Long mesaId,
        Integer numeroMesa,
        StatusPedido status,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
        String observacao,
        Long produtoId
) {
}
