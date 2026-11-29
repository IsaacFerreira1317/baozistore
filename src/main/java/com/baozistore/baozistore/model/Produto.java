package com.baozistore.baozistore.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

// @Entity: diz ao JPA que esta classe representa uma tabela do banco.
// @Table: define o nome da tabela criada no MySQL.
@Entity
@Table(name = "produtos")
public class Produto {

    // @Id: chave primária.
    // @GeneratedValue(IDENTITY): o MySQL gera o número sozinho (AUTO_INCREMENT).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    // BigDecimal evita erros de arredondamento com dinheiro (ao contrário de double).
    // precision = 10 dígitos no total, scale = 2 casas decimais (ex.: 12345678.99)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    // true = disponível em estoque | false = indisponível
    @Column(nullable = false)
    private Boolean estoque;

    // O JPA exige um construtor vazio.
    public Produto() {
    }

    public Produto(String nome, BigDecimal preco, Boolean estoque) {
        this.nome = nome;
        this.preco = preco;
        this.estoque = estoque;
    }

    // Getters e setters: o Spring/Jackson usa para converter de/para JSON.
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public Boolean getEstoque() {
        return estoque;
    }

    public void setEstoque(Boolean estoque) {
        this.estoque = estoque;
    }
}
