package com.baozistore.baozistore.repository;

import com.baozistore.baozistore.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

// Repository de Cliente: operações de banco prontas, sem escrever SQL.
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
