package dev.matheus.repository;

import dev.matheus.model.Pagamento;
import dev.matheus.model.enums.StatusPagamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    boolean existsByPedidoIdAndStatus(Long pedidoId, StatusPagamento status);
}
