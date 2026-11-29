package com.baozistore.baozistore.controller;

import com.baozistore.baozistore.model.Produto;
import com.baozistore.baozistore.repository.ProdutoRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

// Endpoints REST de Produto, todos sob /produtos.
@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoRepository produtoRepository;

    public ProdutoController(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    // POST /produtos -> cadastrar produto
    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Produto produto) {
        String erro = validar(produto);
        if (erro != null) {
            return ResponseEntity.badRequest().body(Map.of("erro", erro)); // 400
        }
        produto.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(produtoRepository.save(produto)); // 201
    }

    // GET /produtos -> listar todos
    @GetMapping
    public List<Produto> listar() {
        return produtoRepository.findAll();
    }

    // GET /produtos/{id} -> buscar por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        return produtoRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> naoEncontrado(id));
    }

    // PUT /produtos/{id} -> atualizar (opcional)
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Produto dados) {
        String erro = validar(dados);
        if (erro != null) {
            return ResponseEntity.badRequest().body(Map.of("erro", erro));
        }
        return produtoRepository.findById(id)
                .<ResponseEntity<?>>map(existente -> {
                    existente.setNome(dados.getNome());
                    existente.setPreco(dados.getPreco());
                    existente.setEstoque(dados.getEstoque());
                    return ResponseEntity.ok(produtoRepository.save(existente));
                })
                .orElseGet(() -> naoEncontrado(id));
    }

    // DELETE /produtos/{id} -> excluir
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!produtoRepository.existsById(id)) {
            return naoEncontrado(id);
        }
        try {
            produtoRepository.deleteById(id);
            return ResponseEntity.noContent().build(); // 204
        } catch (DataIntegrityViolationException e) {
            // O produto está em algum pedido: o banco não deixa apagar.
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("erro", "Não é possível excluir: o produto está em pedidos."));
        }
    }

    // Regras simples de validação. Retorna a mensagem de erro, ou null se estiver tudo certo.
    private String validar(Produto produto) {
        if (produto.getNome() == null || produto.getNome().isBlank()) {
            return "O nome do produto é obrigatório.";
        }
        if (produto.getPreco() == null || produto.getPreco().compareTo(BigDecimal.ZERO) < 0) {
            return "O preço é obrigatório e não pode ser negativo.";
        }
        if (produto.getEstoque() == null) {
            return "O campo estoque (true/false) é obrigatório.";
        }
        return null;
    }

    private ResponseEntity<?> naoEncontrado(Long id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", "Produto não encontrado com id " + id));
    }
}
