package dev.matheus.specification;

import dev.matheus.dto.PedidoFiltroRequest;
import dev.matheus.model.Pedido;
import dev.matheus.model.PedidoItem;
import dev.matheus.model.enums.StatusPedido;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PedidoSpecification {

    public static Specification<Pedido> comFiltro(PedidoFiltroRequest filtro) {
        return Specification
                .where(mesaIdIgual(filtro.mesaId()))
                .and(numeroMesaIgual(filtro.numeroMesa()))
                .and(statusIgual(filtro.status()))
                .and(abertoDesde(filtro.dataInicio()))
                .and(abertoAte(filtro.dataFim()))
                .and(observacaoContem(filtro.observacao()))
                .and(contemProduto(filtro.produtoId()));
    }

    private static Specification<Pedido> mesaIdIgual(Long mesaId) {
        return (root, query, cb) -> {
            if (mesaId == null) {
                return null;
            }
            return cb.equal(root.get("mesa").get("id"), mesaId);
        };
    }

    private static Specification<Pedido> numeroMesaIgual(Integer numeroMesa) {
        return (root, query, cb) -> {
            if (numeroMesa == null) {
                return null;
            }
            return cb.equal(root.get("mesa").get("numero"), numeroMesa);
        };
    }

    private static Specification<Pedido> statusIgual(StatusPedido status) {
        return (root, query, cb) -> {
            if (status == null) {
                return null;
            }
            return cb.equal(root.get("status"), status);
        };
    }

    private static Specification<Pedido> abertoDesde(LocalDate dataInicio) {
        return (root, query, cb) -> {
            if (dataInicio == null) {
                return null;
            }
            return cb.greaterThanOrEqualTo(root.<LocalDateTime>get("dataAbertura"), dataInicio.atStartOfDay());
        };
    }

    private static Specification<Pedido> abertoAte(LocalDate dataFim) {
        return (root, query, cb) -> {
            if (dataFim == null) {
                return null;
            }
            return cb.lessThan(root.<LocalDateTime>get("dataAbertura"), dataFim.plusDays(1).atStartOfDay());
        };
    }

    private static Specification<Pedido> observacaoContem(String observacao) {
        return (root, query, cb) -> {
            if (observacao == null || observacao.isBlank()) {
                return null;
            }
            return cb.like(cb.lower(root.get("observacao")), "%" + observacao.toLowerCase() + "%");
        };
    }

    private static Specification<Pedido> contemProduto(Long produtoId) {
        return (root, query, cb) -> {
            if (produtoId == null) {
                return null;
            }

            Subquery<Long> subquery = query.subquery(Long.class);
            Root<PedidoItem> item = subquery.from(PedidoItem.class);

            subquery.select(item.<Long>get("id"))
                    .where(
                            cb.equal(item.get("pedido"), root),
                            cb.equal(item.get("produto").get("id"), produtoId)
                    );

            return cb.exists(subquery);
        };
    }
}