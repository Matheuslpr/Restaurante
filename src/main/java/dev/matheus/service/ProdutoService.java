package dev.matheus.service;

import dev.matheus.dto.ProdutoRequest;
import dev.matheus.dto.ProdutoResponse;
import dev.matheus.model.CategoriaProduto;
import dev.matheus.model.Produto;
import dev.matheus.repository.CategoriaProdutoRepository;
import dev.matheus.repository.ProdutoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;
    private final CategoriaProdutoRepository categoriaProdutoRepository;

    public ProdutoService(ProdutoRepository repository, CategoriaProdutoRepository categoriaProdutoRepository) {
        this.repository = repository;
        this.categoriaProdutoRepository = categoriaProdutoRepository;
    }


    public ProdutoResponse cadastrar(ProdutoRequest request) {
        CategoriaProduto categoria = buscarCategoriaPorId(request.categoriaId());

        Produto produto = request.toEntity(categoria);

        Produto produtoSalvo = repository.save(produto);

        return ProdutoResponse.fromEntity(produtoSalvo);
    }

    public Page<ProdutoResponse> listar(Pageable pageable) {
        return repository.findAll(pageable)
                .map(ProdutoResponse::fromEntity);
    }

    public ProdutoResponse buscarPorId(Long id) {
        Produto produto = buscarProdutoPorId(id);
        return ProdutoResponse.fromEntity(produto);
    }

    public ProdutoResponse atualizar(Long id, ProdutoRequest request) {
        Produto produto = buscarProdutoPorId(id);
        CategoriaProduto categoria = buscarCategoriaPorId(request.categoriaId());

        request.preencher(produto, categoria);

        Produto produtoAtualizado = repository.save(produto);

        return ProdutoResponse.fromEntity(produtoAtualizado);
    }

    public void excluir(Long id) {
        Produto produto = buscarProdutoPorId(id);
        repository.delete(produto);
    }

    private Produto buscarProdutoPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado."));
    }

    private CategoriaProduto buscarCategoriaPorId(Long id) {
        return categoriaProdutoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada."));
    }
}
