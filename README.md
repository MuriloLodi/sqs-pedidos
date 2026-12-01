# Pipeline de Pedidos com AWS SQS

Três aplicações Java 21 independentes (AWS SDK v2) que conversam só por filas SQS:

```
Portal de Vendas ──► pedidos-novos ──► Analisador de Crédito ──► pedidos-aprovados ──► Sistema de Logística
   (status CRIADO)                       (CRIADO → APROVADO)                              (log de saída)
```

| Módulo | O que faz |
|---|---|
| `comum` | Cliente SQS (perfil do aws-cli + endpoint customizado), modelo `Pedido`, JSON, criação das filas e o consumidor com long polling |
| `portal-vendas` | Lê código, produto, quantidade e valor pelo console e envia o JSON para `pedidos-novos` |
| `analisador-credito` | Consome `pedidos-novos`, muda o status para APROVADO, envia para `pedidos-aprovados` e só então apaga a original |
| `sistema-logistica` | Consome `pedidos-aprovados`, registra a saída do produto e apaga a mensagem |

## Requisitos atendidos

- **Apagar só depois de processar:** `ConsumidorFila` chama `deleteMessage` apenas se o processamento terminou sem exceção. Se falhar, a mensagem volta para a fila quando o visibility timeout acaba.
- **Long polling:** `waitTimeSeconds(20)` em cada leitura e `ReceiveMessageWaitTimeSeconds=20` na criação da fila.
- **Endpoint customizado (LocalStack):** lido de `endpoint_url` no `~/.aws/config` do perfil, ou da variável `SQS_ENDPOINT`. Credenciais vêm de `~/.aws/credentials`.
- **Logging:** SLF4J + Logback com ERROR, WARN, INFO e DEBUG.

## Como rodar

1. Subir o LocalStack: `docker compose up -d`
2. Configurar o perfil `localstack` do aws-cli:

`~/.aws/credentials`
```
[localstack]
aws_access_key_id = test
aws_secret_access_key = test
```

`~/.aws/config`
```
[profile localstack]
region = us-east-1
endpoint_url = http://localhost:4566
```

3. Compilar: `mvn package`
4. Em três terminais (PowerShell), com `$env:AWS_PROFILE="localstack"`:

```
java -jar sistema-logistica/target/sistema-logistica.jar
java -jar analisador-credito/target/analisador-credito.jar
java -jar portal-vendas/target/portal-vendas.jar
```

Sem `endpoint_url` e com credenciais reais, as mesmas aplicações usam o SQS da AWS.
