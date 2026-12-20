package dev.matheus.service;

import dev.matheus.dto.FechamentoContaRequest;
import dev.matheus.dto.FechamentoContaResponse;
import dev.matheus.exception.ConflitoException;
import dev.matheus.exception.RecursoNaoEncontradoException;
import dev.matheus.exception.RegraNegocioException;
import dev.matheus.model.FechamentoConta;
import dev.matheus.model.Pedido;
import dev.matheus.model.PedidoItem;
import dev.matheus.model.enums.StatusItemPedido;
import dev.matheus.model.enums.StatusPedido;
import dev.matheus.repository.FechamentoContaRepository;
import dev.matheus.repository.PedidoItemRepository;
import dev.matheus.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class FechamentoContaService {

    private final PedidoRepository pedidoRepository;
    private final PedidoItemRepository pedidoItemRepository;
    private final FechamentoContaRepository fechamentoContaRepository;

    public FechamentoContaService(
            PedidoRepository pedidoRepository,
            PedidoItemRepository pedidoItemRepository,
            FechamentoContaRepository fechamentoContaRepository
    ) {
        this.pedidoRepository = pedidoRepository;
        this.pedidoItemRepository = pedidoItemRepository;
        this.fechamentoContaRepository = fechamentoContaRepository;
    }

    @Transactional
    public FechamentoContaResponse fecharConta(Long pedidoId, FechamentoContaRequest request) {
        Pedido pedido = buscarPedidoPorId(pedidoId);

        if (pedido.getStatus() == StatusPedido.FECHADO) {
            throw new RegraNegocioException("Pedido já está fechado.");
        }

        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new RegraNegocioException("Pedido cancelado não pode ser fechado.");
        }

        if (fechamentoContaRepository.existsByPedidoId(pedidoId)) {
            throw new ConflitoException("Já existe fechamento para este pedido.");
        }

        List<PedidoItem> itens = pedidoItemRepository.findByPedidoIdAndStatusNot(pedidoId, StatusItemPedido.CANCELADO);

        if (itens.isEmpty()) {
            throw new RegraNegocioException("Não é possível fechar uma conta sem itens.");
        }

        boolean existeItemNaoEntregue = itens.stream()
                .anyMatch(item -> item.getStatus() != StatusItemPedido.ENTREGUE);

        if (existeItemNaoEntregue){
            throw new RegraNegocioException("Todos os itens precisam estar entregues para fechar a conta.");
        }

        BigDecimal subtotal = itens.stream()
                .map(item -> item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal taxaServico = request.taxaServico() != null ? request.taxaServico() : BigDecimal.ZERO;
        BigDecimal desconto = request.desconto() != null ? request.desconto() : BigDecimal.ZERO;

        if (taxaServico.compareTo(BigDecimal.ZERO) < 0) {
            throw new RegraNegocioException("Taxa de serviço não pode ser negativa.");
        }

        if (desconto.compareTo(BigDecimal.ZERO) < 0) {
            throw new RegraNegocioException("Desconto não pode ser negativo.");
        }

        BigDecimal total = subtotal.add(taxaServico).subtract(desconto);

        if (total.compareTo(BigDecimal.ZERO) < 0) {
            throw new RegraNegocioException("Total da conta não pode ser negativo.");
        }

        FechamentoConta fechamento = new FechamentoConta();
        fechamento.setPedido(pedido);
        fechamento.setSubtotal(subtotal);
        fechamento.setTaxaServico(taxaServico);
        fechamento.setDesconto(desconto);
        fechamento.setTotal(total);

        pedido.setStatus(StatusPedido.FECHADO);
        pedido.setDataFechamento(LocalDateTime.now());

        FechamentoConta fechamentoSalvo = fechamentoContaRepository.save(fechamento);
        pedidoRepository.save(pedido);

        return FechamentoContaResponse.fromEntity(fechamentoSalvo);
    }

    public FechamentoContaResponse buscarPorPedido(Long pedidoId) {
        FechamentoConta fechamento = fechamentoContaRepository.findByPedidoId(pedidoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fechamento não encontrado para este pedido."));

        return FechamentoContaResponse.fromEntity(fechamento);
    }

    private Pedido buscarPedidoPorId(Long pedidoId) {
        return pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado."));
    }
}