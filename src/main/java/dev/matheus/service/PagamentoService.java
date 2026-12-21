package dev.matheus.service;

import dev.matheus.client.PagamentoClient;
import dev.matheus.dto.PagamentoRequest;
import dev.matheus.dto.PagamentoResponse;
import dev.matheus.exception.ConflitoException;
import dev.matheus.exception.RecursoNaoEncontradoException;
import dev.matheus.exception.RegraNegocioException;
import dev.matheus.exception.ServicoExternoException;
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
import feign.FeignException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;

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

        FormaPagamento forma = converterFormaPagamento(formaPagamento);


        FechamentoConta fechamento = fechamentoRepository.findByPedidoId(pedidoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada."));

        if (pagamentoRepository.existsByPedidoIdAndStatus(pedidoId, StatusPagamento.APROVADO)){
            throw new ConflitoException("Este pedido já foi pago.");
        }

        PagamentoResponse response = chamarGateway(fechamento, forma);

        if (response == null || !"APROVADO".equals(response.status())) {
            throw new RegraNegocioException("Pagamento não aprovado pelo gateway.");
        }

        Pedido pedido = fechamento.getPedido();
        pedido.setStatus(StatusPedido.FECHADO);

        Mesa mesa = pedido.getMesa();
        mesa.setStatus(StatusMesa.LIVRE);

        Pagamento pagamento = new Pagamento();
        pagamento.setPedido(pedido);
        pagamento.setFormaPagamento(forma);
        pagamento.setStatus(StatusPagamento.APROVADO);
        pagamento.setValor(fechamento.getTotal());
        pagamento.setDataPagamento(LocalDateTime.now());

        pedidoRepository.save(pedido);
        mesaRepository.save(mesa);
        pagamentoRepository.save(pagamento);
    }
    private PagamentoResponse chamarGateway(FechamentoConta fechamento, FormaPagamento forma) {
        try {
            return pagamentoClient.processar(new PagamentoRequest(fechamento.getTotal(), forma.name()));
        } catch (FeignException e) {
            throw new ServicoExternoException("Gateway de pagamento indisponível. Tente novamente.", e);
        }
    }

    private FormaPagamento converterFormaPagamento(String valor) {
        try {
            return FormaPagamento.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException(
                    "Forma de pagamento inválida. Valores aceitos: " + Arrays.toString(FormaPagamento.values()));
        }
    }
}