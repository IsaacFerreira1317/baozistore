package com.baozistore.baozistore.repository;

import com.baozistore.baozistore.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

// Repository de Pedido: operações de banco prontas, sem escrever SQL.
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
}
