package dev.matheus.service;


import dev.matheus.client.PagamentoClient;
import dev.matheus.dto.PagamentoRequest;
import dev.matheus.dto.PagamentoResponse;
import dev.matheus.exception.RegraNegocioException;
import dev.matheus.model.FechamentoConta;
import dev.matheus.model.Mesa;
import dev.matheus.model.Pagamento;
import dev.matheus.model.Pedido;
import dev.matheus.model.enums.FormaPagamento;
import dev.matheus.model.enums.StatusMesa;
import dev.matheus.model.enums.StatusPagamento;
import dev.matheus.model.enums.StatusPedido;
import dev.matheus.repository.FechamentoContaRepository;
import dev.matheus.repository.MesaRepository;
import dev.matheus.repository.PagamentoRepository;
import dev.matheus.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagamentoService {

    private final PagamentoClient pagamentoClient;
    private final FechamentoContaRepository fechamentoRepository;
    private final PedidoRepository pedidoRepository;
    private final MesaRepository mesaRepository;
    private final PagamentoRepository pagamentoRepository;

    public PagamentoService(
            PagamentoClient pagamentoClient,
            FechamentoContaRepository fechamentoRepository,
            PedidoRepository pedidoRepository,
            MesaRepository mesaRepository,
            PagamentoRepository pagamentoRepository
    ) {
        this.pagamentoClient = pagamentoClient;
        this.fechamentoRepository = fechamentoRepository;
        this.pedidoRepository = pedidoRepository;
        this.mesaRepository = mesaRepository;
        this.pagamentoRepository = pagamentoRepository;
    }

    @Transactional
    public void pagar(Long pedidoId, String formaPagamento) {

        FechamentoConta fechamento = fechamentoRepository.findByPedidoId(pedidoId)
                .orElseThrow(() -> new RegraNegocioException("Conta não encontrada."));

        PagamentoResponse response = pagamentoClient.processar(
                new PagamentoRequest(
                        fechamento.getTotal().doubleValue(),
                        formaPagamento
                )
        );

        if ("APROVADO".equals(response.status())) {
            Pedido pedido = fechamento.getPedido();
            pedido.setStatus(StatusPedido.FECHADO);

            Mesa mesa = pedido.getMesa();
            mesa.setStatus(StatusMesa.LIVRE);

            Pagamento pagamento = new Pagamento();
            pagamento.setPedido(pedido);
            pagamento.setFormaPagamento(FormaPagamento.valueOf(formaPagamento));
            pagamento.setStatus(StatusPagamento.APROVADO);
            pagamento.setValor(fechamento.getTotal());
            pagamento.setDataPagamento(fechamento.getDataFechamento());

            pedidoRepository.save(pedido);
            mesaRepository.save(mesa);
            pagamentoRepository.save(pagamento);
        }
    }
}