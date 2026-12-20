package dev.matheus.service;

import dev.matheus.dto.PedidoItemRequest;
import dev.matheus.dto.PedidoItemResponse;
import dev.matheus.dto.PedidoRequest;
import dev.matheus.dto.PedidoResponse;
import dev.matheus.exception.RecursoNaoEncontradoException;
import dev.matheus.exception.RegraNegocioException;
import dev.matheus.model.Mesa;
import dev.matheus.model.Pedido;
import dev.matheus.model.PedidoItem;
import dev.matheus.model.Produto;
import dev.matheus.model.enums.StatusItemPedido;
import dev.matheus.model.enums.StatusMesa;
import dev.matheus.model.enums.StatusPedido;
import dev.matheus.repository.MesaRepository;
import dev.matheus.repository.PedidoItemRepository;
import dev.matheus.repository.PedidoRepository;
import dev.matheus.repository.ProdutoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PedidoService {


    private final PedidoRepository pedidoRepository;
    private final MesaRepository mesaRepository;
    private final ProdutoRepository produtoRepository;
    private final PedidoItemRepository pedidoItemRepository;

    public PedidoService(
            PedidoRepository pedidoRepository,
            MesaRepository mesaRepository,
            ProdutoRepository produtoRepository,
            PedidoItemRepository pedidoItemRepository
    ) {
        this.pedidoRepository = pedidoRepository;
        this.mesaRepository = mesaRepository;
        this.produtoRepository = produtoRepository;
        this.pedidoItemRepository = pedidoItemRepository;
    }

    @Transactional
    public PedidoResponse abrirPedido(PedidoRequest request) {
        Mesa mesa = mesaRepository.findById(request.mesaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Mesa não encontrada."));

        if (mesa.getStatus() != StatusMesa.LIVRE) {
            throw new RegraNegocioException("Mesa não está livre para abertura de pedido.");
        }

        Pedido pedido = new Pedido();
        pedido.setMesa(mesa);
        pedido.setStatus(StatusPedido.ABERTO);
        pedido.setObservacao(request.observacao());

        mesa.setStatus(StatusMesa.OCUPADA);

        Pedido pedidoSalvo = pedidoRepository.save(pedido);

        mesaRepository.save(mesa);

        return PedidoResponse.fromEntity(pedidoSalvo);
    }

    public Page<PedidoResponse> listar(Pageable pageable) {
        return pedidoRepository.findAll(pageable)
                .map(PedidoResponse::fromEntity);
    }

    public PedidoResponse buscarPorId(Long id) {
        return PedidoResponse.fromEntity(buscarPedidoPorId(id));
    }

    @Transactional
    public PedidoItemResponse adicionarItem(Long pedidoId, PedidoItemRequest request) {
        Pedido pedido = buscarPedidoPorId(pedidoId);

        if (pedido.getStatus() != StatusPedido.ABERTO) {
            throw new RegraNegocioException("Só é possível adicionar itens em pedidos abertos.");
        }

        Produto produto = produtoRepository.findById(request.produtoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado."));

        if (!Boolean.TRUE.equals(produto.getDisponivel())) {
            throw new RegraNegocioException("Produto indisponível no cardápio.");
        }

        if (request.quantidade() == null || request.quantidade() <= 0) {
            throw new RegraNegocioException("A quantidade deve ser maior que zero.");
        }

        PedidoItem item = new PedidoItem();
        item.setPedido(pedido);
        item.setProduto(produto);
        item.setQuantidade(request.quantidade());
        item.setPrecoUnitario(produto.getPreco());
        item.setObservacao(request.observacao());
        item.setStatus(StatusItemPedido.PENDENTE);

        PedidoItem itemSalvo = pedidoItemRepository.save(item);

        return PedidoItemResponse.fromEntity(itemSalvo);
    }

    public List<PedidoItemResponse> listarItens(Long pedidoId) {
        buscarPedidoPorId(pedidoId);

        return pedidoItemRepository.findByPedidoId(pedidoId)
                .stream()
                .map(PedidoItemResponse::fromEntity)
                .toList();
    }

    private Pedido buscarPedidoPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado."));
    }
}
