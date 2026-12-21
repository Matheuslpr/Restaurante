package dev.matheus.service;


import dev.matheus.dto.CozinhaItemResponse;
import dev.matheus.exception.RecursoNaoEncontradoException;
import dev.matheus.exception.RegraNegocioException;
import dev.matheus.model.PedidoItem;
import dev.matheus.model.enums.StatusItemPedido;
import dev.matheus.repository.PedidoItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CozinhaService {

    private final PedidoItemRepository repository;

    public CozinhaService(PedidoItemRepository repository) {
        this.repository = repository;
    }

    public List<CozinhaItemResponse> listarItensPendentes() {
        return repository.buscarItensComProdutoEpedido(StatusItemPedido.PENDENTE)
                .stream()
                .map(CozinhaItemResponse::fromEntity)
                .toList();
    }

    public List<CozinhaItemResponse> listarItensEmPreparo() {
        return repository.buscarItensComProdutoEpedido(StatusItemPedido.EM_PREPARO)
                .stream()
                .map(CozinhaItemResponse::fromEntity)
                .toList();
    }

    @Transactional
    public CozinhaItemResponse iniciarPreparo(Long itemId) {
        PedidoItem item = buscarItemPorId(itemId);

        if (item.getStatus() != StatusItemPedido.PENDENTE) {
            throw new RegraNegocioException("Somente itens pendentes podem iniciar preparo.");
        }

        item.setStatus(StatusItemPedido.EM_PREPARO);
        item.setDataInicioPreparo(LocalDateTime.now());

        return CozinhaItemResponse.fromEntity(repository.save(item));
    }

    @Transactional
    public CozinhaItemResponse marcarComoPronto(Long itemId) {
        PedidoItem item = buscarItemPorId(itemId);

        if (item.getStatus() != StatusItemPedido.EM_PREPARO) {
            throw new RegraNegocioException("Somente itens em preparo podem ser marcados como prontos.");
        }

        item.setStatus(StatusItemPedido.PRONTO);
        item.setDataPronto(LocalDateTime.now());

        return CozinhaItemResponse.fromEntity(repository.save(item));
    }

    @Transactional
    public CozinhaItemResponse entregarItem(Long itemId) {
        PedidoItem item = buscarItemPorId(itemId);

        if (item.getStatus() != StatusItemPedido.PRONTO) {
            throw new RegraNegocioException("Somente itens prontos podem ser entregues.");
        }

        item.setStatus(StatusItemPedido.ENTREGUE);
        item.setDataEntrega(LocalDateTime.now());

        return CozinhaItemResponse.fromEntity(repository.save(item));
    }

    private PedidoItem buscarItemPorId(Long itemId) {
        return repository.findById(itemId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item do pedido não encontrado."));
    }
}
