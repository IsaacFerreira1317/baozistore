package com.baozistore.baozistore.dto;

// DTO (Data Transfer Object): classe simples usada só para RECEBER os dados do JSON
// de um pedido. O cliente envia apenas os IDs; quem busca os objetos completos
// no banco é o PedidoController.
//
// Exemplo de JSON:
// { "clienteId": 1, "produtoId": 1, "quantidade": 3 }
public class PedidoRequest {

    private Long clienteId;
    private Long produtoId;
    private Integer quantidade;

    public PedidoRequest() {
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public Long getProdutoId() {
        return produtoId;
    }

    public void setProdutoId(Long produtoId) {
        this.produtoId = produtoId;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }
}
