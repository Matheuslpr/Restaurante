package dev.matheus.service;

import dev.matheus.dto.ProdutoFiltroRequest;
import dev.matheus.dto.ProdutoRequest;
import dev.matheus.dto.ProdutoResponse;
import dev.matheus.exception.ConflitoException;
import dev.matheus.exception.RecursoNaoEncontradoException;
import dev.matheus.exception.RegraNegocioException;
import dev.matheus.model.CategoriaProduto;
import dev.matheus.model.Produto;
import dev.matheus.repository.CategoriaProdutoRepository;
import dev.matheus.repository.PedidoItemRepository;
import dev.matheus.repository.ProdutoRepository;
import dev.matheus.specification.ProdutoSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final CategoriaProdutoRepository categoriaProdutoRepository;
    private final PedidoItemRepository pedidoItemRepository;

    public ProdutoService(ProdutoRepository produtoRepository, CategoriaProdutoRepository categoriaProdutoRepository, PedidoItemRepository pedidoItemRepository) {
        this.produtoRepository = produtoRepository;
        this.categoriaProdutoRepository = categoriaProdutoRepository;
        this.pedidoItemRepository = pedidoItemRepository;
    }

    @Transactional
    public ProdutoResponse cadastrar(ProdutoRequest request) {

        CategoriaProduto categoria = buscarCategoriaPorId(request.categoriaId());

        Produto produto = request.toEntity(categoria);
        Produto produtoSalvo = produtoRepository.save(produto);

        return ProdutoResponse.fromEntity(produtoSalvo);
    }

    public Page<ProdutoResponse> listar(ProdutoFiltroRequest filtro, Pageable pageable) {
        return produtoRepository.findAll(ProdutoSpecification.comFiltro(filtro), pageable)
                .map(ProdutoResponse::fromEntity);
    }

    public ProdutoResponse buscarPorId(Long id) {
        return ProdutoResponse.fromEntity(buscarProdutoPorId(id));
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest request) {
        Produto produto = buscarProdutoPorId(id);
        CategoriaProduto categoria = buscarCategoriaPorId(request.categoriaId());

        request.preencher(produto, categoria);

        Produto produtoAtualizado = produtoRepository.save(produto);

        return ProdutoResponse.fromEntity(produtoAtualizado);
    }

    @Transactional
    public void excluir(Long id) {
        Produto produto = buscarProdutoPorId(id);

        if(pedidoItemRepository.existsByProdutoId(id)){
            throw new ConflitoException(
                    "Produto já foi usado em pedidos. Marque-o como indisponível em vez de excluir.");
        }
        produtoRepository.delete(produto);
    }


    private Produto buscarProdutoPorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado."));
    }

    private CategoriaProduto buscarCategoriaPorId(Long id) {
        CategoriaProduto categoria = categoriaProdutoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada."));

        if (!Boolean.TRUE.equals(categoria.getAtiva())) {
            throw new RegraNegocioException("Categoria inativa.");
        }
        return categoria;
    }
}
