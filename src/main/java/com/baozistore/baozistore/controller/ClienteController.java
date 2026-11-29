package com.baozistore.baozistore.controller;

import com.baozistore.baozistore.model.Cliente;
import com.baozistore.baozistore.repository.ClienteRepository;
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

import java.util.List;
import java.util.Map;

// @RestController: esta classe responde requisições HTTP e devolve JSON.
// @RequestMapping("/clientes"): todos os endpoints daqui começam com /clientes.
@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteRepository clienteRepository;

    // Injeção de dependência: o Spring entrega o repository pronto pelo construtor.
    public ClienteController(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    // POST /clientes -> cadastrar cliente
    // @RequestBody converte o JSON recebido em um objeto Cliente.
    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Cliente cliente) {
        if (cliente.getNome() == null || cliente.getNome().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "O nome do cliente é obrigatório."));
        }
        cliente.setId(null); // garante que será um INSERT novo
        Cliente salvo = clienteRepository.save(cliente);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo); // 201
    }

    // GET /clientes -> listar todos
    @GetMapping
    public List<Cliente> listar() {
        return clienteRepository.findAll(); // 200
    }

    // GET /clientes/{id} -> buscar por ID
    // @PathVariable pega o {id} da URL.
    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        return clienteRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok) // 200
                .orElseGet(() -> naoEncontrado(id));        // 404
    }

    // PUT /clientes/{id} -> atualizar (opcional)
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Cliente dados) {
        if (dados.getNome() == null || dados.getNome().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "O nome do cliente é obrigatório."));
        }
        return clienteRepository.findById(id)
                .<ResponseEntity<?>>map(existente -> {
                    existente.setNome(dados.getNome());
                    existente.setEmail(dados.getEmail());
                    existente.setTelefone(dados.getTelefone());
                    return ResponseEntity.ok(clienteRepository.save(existente));
                })
                .orElseGet(() -> naoEncontrado(id));
    }

    // DELETE /clientes/{id} -> excluir
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) {
        if (!clienteRepository.existsById(id)) {
            return naoEncontrado(id); // 404
        }
        try {
            clienteRepository.deleteById(id);
            return ResponseEntity.noContent().build(); // 204
        } catch (DataIntegrityViolationException e) {
            // O cliente possui pedidos: o banco não deixa apagar.
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("erro", "Não é possível excluir: o cliente possui pedidos."));
        }
    }

    private ResponseEntity<?> naoEncontrado(Long id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", "Cliente não encontrado com id " + id));
    }
}
