package dev.matheus.repository;

import dev.matheus.model.FechamentoConta;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FechamentoContaRepository extends JpaRepository<FechamentoConta, Long> {

    boolean existsByPedidoId(Long pedidoId);

    @EntityGraph(attributePaths = {"pedido", "pedido.mesa"})
    Optional<FechamentoConta> findByPedidoId(Long pedidoId);
}
