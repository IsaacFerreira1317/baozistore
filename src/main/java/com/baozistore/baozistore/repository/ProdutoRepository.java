package com.baozistore.baozistore.repository;

import com.baozistore.baozistore.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

// Basta estender JpaRepository<Entidade, TipoDoId>.
// O Spring cria sozinho a implementação com: save, findAll, findById,
// deleteById, existsById, count... Nenhum SQL necessário.
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
