package br.edu.utfpr.pedidos.comum;

import java.math.BigDecimal;

public record Pedido(String codigo, String produto, int quantidade, BigDecimal valor, StatusPedido status) {

    public Pedido comStatus(StatusPedido novoStatus) {
        return new Pedido(codigo, produto, quantidade, valor, novoStatus);
    }

    public BigDecimal total() {
        return valor.multiply(BigDecimal.valueOf(quantidade));
    }
}
