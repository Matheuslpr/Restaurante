package dev.matheus.specification;

import dev.matheus.dto.ProdutoFiltroRequest;
import dev.matheus.model.Produto;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProdutoSpecification {

    public static Specification<Produto> comFiltro(ProdutoFiltroRequest filtro) {
        return Specification
                .where(nomeContem(filtro.nome()))
                .and(categoriaIgual(filtro.categoriaId()))
                .and(disponivelIgual(filtro.disponivel()))
                .and(precoMinimo(filtro.precoMin()))
                .and(precoMaximo(filtro.precoMax()))
                .and(tempoPreparoMaximo(filtro.tempoPreparoMaximo()));
    }


    private static Specification<Produto> nomeContem(String nome) {
        return (root, query, cb) -> {
            if (nome == null || nome.isBlank()) {
                return null;
            }
            return cb.like(cb.lower(root.get("nome")), "%" + nome.toLowerCase() + "%");
        };
    }


    private static Specification<Produto> categoriaIgual(Long categoriaId) {
        return (root, query, cb) -> {
            if (categoriaId == null) {
                return null;
            }
            return cb.equal(root.get("categoria").get("id"), categoriaId);
        };
    }


    private static Specification<Produto> disponivelIgual(Boolean disponivel) {
        return (root, query, cb) -> {
            if (disponivel == null) {
                return null;
            }
            return cb.equal(root.get("disponivel"), disponivel);
        };
    }


    private static Specification<Produto> precoMinimo(BigDecimal precoMin) {
        return (root, query, cb) -> {
            if (precoMin == null) {
                return null;
            }
            return cb.greaterThanOrEqualTo(root.<BigDecimal>get("preco"), precoMin);
        };
    }


    private static Specification<Produto> precoMaximo(BigDecimal precoMax) {
        return (root, query, cb) -> {
            if (precoMax == null) {
                return null;
            }
            return cb.lessThanOrEqualTo(root.<BigDecimal>get("preco"), precoMax);
        };
    }


    private static Specification<Produto> tempoPreparoMaximo(Integer tempoMaximo) {
        return (root, query, cb) -> {
            if (tempoMaximo == null) {
                return null;
            }
            return cb.lessThanOrEqualTo(root.<Integer>get("tempoPreparoMinutos"), tempoMaximo);
        };
    }
}