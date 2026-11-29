package com.baozistore.baozistore.config;

import com.baozistore.baozistore.model.Cliente;
import com.baozistore.baozistore.model.Pedido;
import com.baozistore.baozistore.model.Produto;
import com.baozistore.baozistore.repository.ClienteRepository;
import com.baozistore.baozistore.repository.PedidoRepository;
import com.baozistore.baozistore.repository.ProdutoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

// Carrega a situação fictícia do trabalho (cliente, produto e pedido) quando a
// aplicação inicia. Só roda se no application.properties estiver:
//     baozi.dados-iniciais=true
// e apenas se a tabela de clientes estiver vazia (não duplica dados).
@Configuration
public class DadosIniciais {

    @Bean
    @ConditionalOnProperty(name = "baozi.dados-iniciais", havingValue = "true")
    CommandLineRunner carregarDados(ClienteRepository clienteRepository,
                                    ProdutoRepository produtoRepository,
                                    PedidoRepository pedidoRepository) {
        return args -> {
            if (clienteRepository.count() > 0) {
                return;
            }
            // Cliente: nome + RU
            Cliente cliente = clienteRepository.save(
                    new Cliente("IsaacSantos5280711", "isaac@email.com", "11999999999"));
            // Produto vendido por unidade
            Produto produto = produtoRepository.save(
                    new Produto("Baozi Tradicional", new BigDecimal("8.50"), true));
            // Pedido de 3 unidades
            pedidoRepository.save(new Pedido(cliente, produto, 3));
        };
    }
}
