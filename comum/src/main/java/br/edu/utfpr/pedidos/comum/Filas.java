package br.edu.utfpr.pedidos.comum;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.CreateQueueRequest;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;

import java.util.Map;

public final class Filas {

    public static final String PEDIDOS_NOVOS = "pedidos-novos";
    public static final String PEDIDOS_APROVADOS = "pedidos-aprovados";
    public static final int ESPERA_LONG_POLLING_SEGUNDOS = 20;

    private static final Logger LOG = LoggerFactory.getLogger(Filas.class);

    private Filas() {
    }

    public static String obterUrl(SqsClient sqs, String nomeFila) {
        String url = sqs.createQueue(CreateQueueRequest.builder()
                        .queueName(nomeFila)
                        .attributes(Map.of(
                                QueueAttributeName.RECEIVE_MESSAGE_WAIT_TIME_SECONDS,
                                String.valueOf(ESPERA_LONG_POLLING_SEGUNDOS)))
                        .build())
                .queueUrl();
        LOG.debug("Fila '{}' disponível em {}", nomeFila, url);
        return url;
    }
}
