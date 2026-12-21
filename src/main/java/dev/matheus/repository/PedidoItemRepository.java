package dev.matheus.repository;

import dev.matheus.model.PedidoItem;
import dev.matheus.model.enums.StatusItemPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PedidoItemRepository extends JpaRepository<PedidoItem, Long> {

    Boolean existsByProdutoId(Long produtoId);

    List<PedidoItem> findByPedidoId(Long pedidoId);

    List<PedidoItem> findByStatusOrderByIdAsc(StatusItemPedido status);

    List<PedidoItem> findByPedidoIdAndStatusNot(Long pedidoId, StatusItemPedido status);

    @Query("""
        SELECT i
        FROM PedidoItem i
        JOIN FETCH i.produto
        JOIN FETCH i.pedido p
        JOIN FETCH p.mesa
        WHERE i.status = :status
        ORDER BY i.id
    """)
    List<PedidoItem> buscarItensComProdutoEpedido(@Param("status") StatusItemPedido status);
}
