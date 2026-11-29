package com.baozistore.baozistore.controller;

import com.baozistore.baozistore.dto.PedidoRequest;
import com.baozistore.baozistore.model.Cliente;
import com.baozistore.baozistore.model.Pedido;
import com.baozistore.baozistore.model.Produto;
import com.baozistore.baozistore.repository.ClienteRepository;
import com.baozistore.baozistore.repository.PedidoRepository;
import com.baozistore.baozistore.repository.ProdutoRepository;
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

import java.util.List;
import java.util.Map;
import java.util.Optional;

// Endpoints REST de Pedido, todos sob /pedidos.
@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    // O pedido precisa dos três repositories: um para salvar o pedido
    // e outros dois para localizar o cliente e o produto pelos IDs.
    public PedidoController(PedidoRepository pedidoRepository,
                            ClienteRepository clienteRepository,
                            ProdutoRepository produtoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
    }

    // POST /pedidos -> registrar pedido
    // Recebe: { "clienteId": 1, "produtoId": 1, "quantidade": 3 }
    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody PedidoRequest request) {
        // 1) Valida a quantidade (regra de negócio)
        ResponseEntity<?> erroQuantidade = validarQuantidade(request);
        if (erroQuantidade != null) {
            return erroQuantidade; // 400
        }

        // 2) Localiza o cliente no banco
        Optional<Cliente> cliente = request.getClienteId() == null
                ? Optional.empty()
                : clienteRepository.findById(request.getClienteId());
        if (cliente.isEmpty()) {
            return naoEncontrado("Cliente não encontrado com id " + request.getClienteId()); // 404
        }

        // 3) Localiza o produto no banco
        Optional<Produto> produto = request.getProdutoId() == null
                ? Optional.empty()
                : produtoRepository.findById(request.getProdutoId());
        if (produto.isEmpty()) {
            return naoEncontrado("Produto não encontrado com id " + request.getProdutoId()); // 404
        }

        // 4) Monta o Pedido ligando os objetos encontrados e salva
        Pedido pedido = new Pedido(cliente.get(), produto.get(), request.getQuantidade());
        Pedido salvo = pedidoRepository.save(pedido);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo); // 201
    }

    // GET /pedidos -> listar todos
    @GetMapping
    public List<Pedido> listar() {
        return pedidoRepository.findAll();
    }

    // GET /pedidos/{id} -> buscar por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        return pedidoRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> naoEncontrado("Pedido não encontrado com id " + id));
    }

    // PUT /pedidos/{id} -> atualizar (opcional). Usa o mesmo JSON do POST.
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody PedidoRequest request) {
        ResponseEntity<?> erroQuantidade = validarQuantidade(request);
        if (erroQuantidade != null) {
            return erroQuantidade;
        }
        Optional<Pedido> existente = pedidoRepository.findById(id);
        if (existente.isEmpty()) {
            return naoEncontrado("Pedido não encontrado com id " + id);
        }
        Optional<Cliente> cliente = request.getClienteId() == null
                ? Optional.empty()
                : clienteRepository.findById(request.getClienteId());
        if (cliente.isEmpty()) {
            return naoEncontrado("Cliente não encontrado com id " + request.getClienteId());
        }
        Optional<Produto> produto = request.getProdutoId() == null
                ? Optional.empty()
                : produtoRepository.findById(request.getProdutoId());
        if (produto.isEmpty()) {
            return naoEncontrado("Produto não encontrado com id " + request.getProdutoId());
        }
        Pedido pedido = existente.get();
        pedido.setCliente(cliente.get());
        pedido.setProduto(produto.get());
        pedido.setQuantidade(request.getQuantidade());
        return ResponseEntity.ok(pedidoRepository.save(pedido));
    }

    // DELETE /pedidos/{id} -> excluir
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!pedidoRepository.existsById(id)) {
            return naoEncontrado("Pedido não encontrado com id " + id);
        }
        pedidoRepository.deleteById(id);
        return ResponseEntity.noContent().build(); // 204
    }

    // Regra: a quantidade deve existir e ser maior que zero.
    private ResponseEntity<?> validarQuantidade(PedidoRequest request) {
        if (request.getQuantidade() == null || request.getQuantidade() <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", "A quantidade deve ser maior que zero."));
        }
        return null;
    }

    private ResponseEntity<?> naoEncontrado(String mensagem) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", mensagem));
    }
}
