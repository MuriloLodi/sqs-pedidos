package br.edu.utfpr.pedidos.logistica;

import br.edu.utfpr.pedidos.comum.ConfiguracaoAws;
import br.edu.utfpr.pedidos.comum.ConsumidorFila;
import br.edu.utfpr.pedidos.comum.Filas;
import br.edu.utfpr.pedidos.comum.Pedido;
import br.edu.utfpr.pedidos.comum.StatusPedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.sqs.SqsClient;

public class SistemaLogisticaApp {

    private static final Logger LOG = LoggerFactory.getLogger(SistemaLogisticaApp.class);

    public static void main(String[] args) {
        LOG.info("Sistema de Logística iniciado");
        try (SqsClient sqs = ConfiguracaoAws.criarClienteSqs()) {
            new ConsumidorFila(sqs, Filas.PEDIDOS_APROVADOS).consumir(SistemaLogisticaApp::registrarSaida);
        }
    }

    private static void registrarSaida(Pedido pedido) {
        if (pedido.status() != StatusPedido.APROVADO) {
            throw new IllegalStateException("Pedido " + pedido.codigo() + " não está aprovado: " + pedido.status());
        }
        LOG.info("SAÍDA CONFIRMADA: pedido {} | {}x {} | R$ {} | separado e enviado para transporte",
                pedido.codigo(), pedido.quantidade(), pedido.produto(), pedido.total());
    }
}
