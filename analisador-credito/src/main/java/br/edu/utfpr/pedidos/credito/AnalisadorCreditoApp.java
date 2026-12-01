package br.edu.utfpr.pedidos.credito;

import br.edu.utfpr.pedidos.comum.ConfiguracaoAws;
import br.edu.utfpr.pedidos.comum.ConsumidorFila;
import br.edu.utfpr.pedidos.comum.Filas;
import br.edu.utfpr.pedidos.comum.Pedido;
import br.edu.utfpr.pedidos.comum.PedidoJson;
import br.edu.utfpr.pedidos.comum.StatusPedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

public class AnalisadorCreditoApp {

    private static final Logger LOG = LoggerFactory.getLogger(AnalisadorCreditoApp.class);

    public static void main(String[] args) {
        LOG.info("Analisador de Crédito iniciado");
        try (SqsClient sqs = ConfiguracaoAws.criarClienteSqs()) {
            String urlPedidosAprovados = Filas.obterUrl(sqs, Filas.PEDIDOS_APROVADOS);
            new ConsumidorFila(sqs, Filas.PEDIDOS_NOVOS)
                    .consumir(pedido -> aprovar(sqs, urlPedidosAprovados, pedido));
        }
    }

    private static void aprovar(SqsClient sqs, String urlPedidosAprovados, Pedido pedido) {
        if (pedido.status() != StatusPedido.CRIADO) {
            LOG.warn("Pedido {} chegou com status {}; esperado {}", pedido.codigo(), pedido.status(), StatusPedido.CRIADO);
        }
        Pedido aprovado = pedido.comStatus(StatusPedido.APROVADO);
        sqs.sendMessage(SendMessageRequest.builder()
                .queueUrl(urlPedidosAprovados)
                .messageBody(PedidoJson.paraJson(aprovado))
                .build());
        LOG.info("Pedido {} no total de R$ {} {} -> {} e enviado para '{}'",
                pedido.codigo(), pedido.total(), pedido.status(), aprovado.status(), Filas.PEDIDOS_APROVADOS);
    }
}
