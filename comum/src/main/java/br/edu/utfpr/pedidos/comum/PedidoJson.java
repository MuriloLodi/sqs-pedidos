package br.edu.utfpr.pedidos.comum;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class PedidoJson {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private PedidoJson() {
    }

    public static String paraJson(Pedido pedido) {
        try {
            return MAPPER.writeValueAsString(pedido);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Falha ao gerar JSON do pedido " + pedido.codigo(), e);
        }
    }

    public static Pedido deJson(String json) {
        try {
            return MAPPER.readValue(json, Pedido.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Payload inválido: " + json, e);
        }
    }
}
