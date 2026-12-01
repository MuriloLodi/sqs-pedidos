package br.edu.utfpr.pedidos.comum;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

import java.util.List;
import java.util.function.Consumer;

public class ConsumidorFila {

    private static final Logger LOG = LoggerFactory.getLogger(ConsumidorFila.class);
    private static final int MAXIMO_MENSAGENS_POR_LEITURA = 10;

    private final SqsClient sqs;
    private final String nomeFila;
    private final String urlFila;
    private volatile boolean ativo = true;

    public ConsumidorFila(SqsClient sqs, String nomeFila) {
        this.sqs = sqs;
        this.nomeFila = nomeFila;
        this.urlFila = Filas.obterUrl(sqs, nomeFila);
    }

    public void consumir(Consumer<Pedido> processador) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> ativo = false));
        LOG.info("Aguardando mensagens na fila '{}' com long polling de {}s", nomeFila, Filas.ESPERA_LONG_POLLING_SEGUNDOS);

        while (ativo) {
            try {
                List<Message> mensagens = receber();
                if (mensagens.isEmpty()) {
                    LOG.debug("Nenhuma mensagem em '{}' nos últimos {}s", nomeFila, Filas.ESPERA_LONG_POLLING_SEGUNDOS);
                }
                mensagens.forEach(mensagem -> processar(mensagem, processador));
            } catch (SdkException e) {
                LOG.error("Erro de comunicação com o SQS na fila '{}': {}", nomeFila, e.getMessage());
                aguardarAntesDeTentarDeNovo();
            }
        }
        LOG.info("Consumidor da fila '{}' encerrado", nomeFila);
    }

    private List<Message> receber() {
        return sqs.receiveMessage(ReceiveMessageRequest.builder()
                        .queueUrl(urlFila)
                        .maxNumberOfMessages(MAXIMO_MENSAGENS_POR_LEITURA)
                        .waitTimeSeconds(Filas.ESPERA_LONG_POLLING_SEGUNDOS)
                        .build())
                .messages();
    }

    private void processar(Message mensagem, Consumer<Pedido> processador) {
        LOG.debug("Mensagem {} recebida: {}", mensagem.messageId(), mensagem.body());
        try {
            processador.accept(PedidoJson.deJson(mensagem.body()));
            apagar(mensagem);
        } catch (IllegalArgumentException e) {
            LOG.warn("Mensagem {} com formato inválido mantida na fila: {}", mensagem.messageId(), e.getMessage());
        } catch (RuntimeException e) {
            LOG.error("Falha ao processar a mensagem {}; ela voltará para a fila: {}", mensagem.messageId(), e.getMessage());
        }
    }

    private void apagar(Message mensagem) {
        sqs.deleteMessage(DeleteMessageRequest.builder()
                .queueUrl(urlFila)
                .receiptHandle(mensagem.receiptHandle())
                .build());
        LOG.debug("Mensagem {} apagada da fila '{}'", mensagem.messageId(), nomeFila);
    }

    private void aguardarAntesDeTentarDeNovo() {
        try {
            Thread.sleep(5_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            ativo = false;
        }
    }
}
