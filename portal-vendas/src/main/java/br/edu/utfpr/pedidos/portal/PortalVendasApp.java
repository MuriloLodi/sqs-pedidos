package br.edu.utfpr.pedidos.portal;

import br.edu.utfpr.pedidos.comum.ConfiguracaoAws;
import br.edu.utfpr.pedidos.comum.Filas;
import br.edu.utfpr.pedidos.comum.Pedido;
import br.edu.utfpr.pedidos.comum.PedidoJson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.util.Optional;
import java.util.Scanner;

public class PortalVendasApp {

    private static final Logger LOG = LoggerFactory.getLogger(PortalVendasApp.class);

    public static void main(String[] args) {
        LOG.info("Portal de Vendas iniciado");
        try (SqsClient sqs = ConfiguracaoAws.criarClienteSqs(); Scanner scanner = new Scanner(System.in)) {
            String urlPedidosNovos = Filas.obterUrl(sqs, Filas.PEDIDOS_NOVOS);
            LeitorPedidoConsole leitor = new LeitorPedidoConsole(scanner);

            Optional<Pedido> pedido = leitor.lerProximo();
            while (pedido.isPresent()) {
                enviar(sqs, urlPedidosNovos, pedido.get());
                pedido = leitor.lerProximo();
            }
        }
        LOG.info("Portal de Vendas encerrado");
    }

    private static void enviar(SqsClient sqs, String urlFila, Pedido pedido) {
        String json = PedidoJson.paraJson(pedido);
        LOG.debug("Payload gerado: {}", json);
        try {
            String idMensagem = sqs.sendMessage(SendMessageRequest.builder()
                            .queueUrl(urlFila)
                            .messageBody(json)
                            .build())
                    .messageId();
            LOG.info("Pedido {} ({}x {}) enviado para '{}' com status {} [mensagem {}]",
                    pedido.codigo(), pedido.quantidade(), pedido.produto(), Filas.PEDIDOS_NOVOS, pedido.status(), idMensagem);
        } catch (SdkException e) {
            LOG.error("Não foi possível enviar o pedido {}: {}", pedido.codigo(), e.getMessage());
        }
    }
}
