# Pagamento

Sistema de **emulacao de pagamentos** em Spring Boot, escrito em arquitetura
hexagonal. Ele recebe uma cobranca, entrega a um gateway, e o gateway responde
depois por **webhook** dizendo se aprovou ou recusou -- que e como funciona um
Stripe ou Mercado Pago de verdade.

## Requisitos

- Java 21
- Maven 3.9+
- Docker (para MySQL e RabbitMQ)

## Subindo tudo

```bash
docker compose up --build
```

Isso sobe MySQL, RabbitMQ e a aplicacao. A API fica em
`http://localhost:8081` e o painel do RabbitMQ em `http://localhost:15672`
(guest/guest).

Para rodar so a infra e subir a aplicacao pela IDE:

```bash
docker compose up mysql rabbitmq
mvn spring-boot:run
```

## Testes

```bash
mvn test
```

Os 26 testes rodam com **H2 em memoria e sem RabbitMQ** -- nao precisa subir
container nenhum. Isso inclui um teste de ponta a ponta que sobe a aplicacao
numa porta real, cria uma cobranca, espera o webhook do gateway chegar e
confere que o status virou `APPROVED`.

---

## Como funciona a emulacao

```
  POST /pagamento/payments
          |
          v
  PaymentService  --->  FakePaymentGateway     ... devolve PENDING na hora
          |                     |
          |                     | (depois do commit, apos um atraso)
          |                     v
          |         POST /pagamento/webhooks/fake   <-- assinado com HMAC-SHA256
          |                     |
          |                     v
          |             WebhookService  ---> APPROVED ou REJECTED
          |                     |
          v                     v
   PaymentCreatedEvent   PaymentApprovedEvent  (RabbitMQ)
```

O gateway falso **nao aprova na hora**, de proposito: um gateway real aceita o
pedido, devolve `PENDING` e so depois avisa o resultado. E isso que torna o
webhook necessario.

### Regra de decisao

Cobrancas no valor configurado em `pagamento.gateway.fake.valor-recusa`
(padrao `666.66`) sao **recusadas**; todas as outras sao **aprovadas**.

E deterministico de proposito: da para demonstrar o caminho de recusa numa
apresentacao sem depender de sorte, e os testes nao ficam intermitentes.

---

## Webhooks: assinatura HMAC

Um endpoint de webhook fica aberto na internet, entao qualquer um poderia
chamar `/webhooks/fake` dizendo "pagamento X foi aprovado". Por isso o gateway
assina cada notificacao e a aplicacao confere a assinatura antes de processar.

**Como e feito aqui** (`WebhookSignature`):

1. O gateway serializa o payload JSON.
2. Calcula `HMAC-SHA256(payload, segredo_compartilhado)` e manda o resultado
   em hexadecimal no header `X-Webhook-Signature`.
3. A aplicacao recalcula o HMAC sobre o corpo recebido e compara.

Tres detalhes que fazem diferenca:

- **A assinatura e conferida sobre o corpo cru**, nao sobre o objeto ja
  desserializado. Por isso o controller recebe `@RequestBody String` e so
  depois converte para objeto: qualquer diferenca de formatacao do JSON
  (um espaco a mais, ordem de campos) mudaria o hash.
- **A comparacao e em tempo constante** (`MessageDigest.isEqual`). Um `equals()`
  comum retorna mais rapido quando os primeiros caracteres ja diferem, e isso
  vaza informacao suficiente para um atacante descobrir a assinatura byte a byte.
- **O segredo vem de variavel de ambiente** (`WEBHOOK_SECRET`), nunca do codigo.

Assinatura ausente ou errada -> **401**, e nada e processado.

### Testando o webhook na mao

```bash
SEGREDO="segredo-de-desenvolvimento-troque-em-producao"
PAYLOAD='{"externalPaymentId":"fake_abc","status":"APPROVED"}'
ASSINATURA=$(printf '%s' "$PAYLOAD" | openssl dgst -sha256 -hmac "$SEGREDO" -hex | awk '{print $2}')

curl -X POST http://localhost:8081/pagamento/webhooks/fake \
  -H "Content-Type: application/json" \
  -H "X-Webhook-Signature: $ASSINATURA" \
  -d "$PAYLOAD"
```

---

## Endpoints

| Metodo | Rota | Descricao |
| --- | --- | --- |
| `POST` | `/pagamento/payments` | Cria a cobranca (volta `PENDING`) |
| `GET` | `/pagamento/payments/{id}` | Consulta o pagamento e o status atual |
| `POST` | `/pagamento/payments/refund` | Estorna um pagamento aprovado |
| `POST` | `/pagamento/webhooks/fake` | Recebe a notificacao assinada do gateway |

### Criando uma cobranca

```bash
curl -X POST http://localhost:8081/pagamento/payments \
  -H 'Content-Type: application/json' \
  -d '{
    "businessReference": "PEDIDO-001",
    "sourceSystem": "loja-virtual",
    "serviceName": "assinatura-mensal",
    "amount": 199.90,
    "gateway": "FAKE",
    "method": "PIX",
    "customerName": "Fulano de Tal",
    "customerEmail": "fulano@exemplo.com",
    "createdAt": "28/08/2026 14:30"
  }'
```

Volta `PENDING`. Alguns segundos depois, consulte de novo -- ja estara `APPROVED`.

### Codigos de erro

| Situacao | HTTP |
| --- | --- |
| Campos invalidos no corpo | `400` (com a lista de campos) |
| Webhook sem assinatura ou com assinatura errada | `401` |
| Pagamento inexistente | `404` |
| `businessReference` duplicado | `409` |
| Estorno de pagamento nao aprovado | `409` |
| Gateway sem implementacao (ex.: `MERCADO_PAGO`) | `422` |

---

## Mensageria (RabbitMQ)

A aplicacao tambem aceita pedidos por fila e publica os eventos de saida no
exchange `payment.events`.

| Fila / routing key | Direcao |
| --- | --- |
| `payment-request` | entrada: cria pagamento |
| `refund-request` | entrada: pede estorno |
| `payment.created` / `.approved` / `.rejected` / `.cancelled` / `.refunded` | saida |

---

## Configuracao

Tudo tem valor padrao para desenvolvimento; em producao use variaveis de ambiente.

| Propriedade | Variavel | Padrao |
| --- | --- | --- |
| `pagamento.webhook.secret` | `WEBHOOK_SECRET` | segredo de desenvolvimento |
| `pagamento.gateway.fake.callback-enabled` | — | `true` |
| `pagamento.gateway.fake.callback-delay` | — | `2s` |
| `pagamento.gateway.fake.valor-recusa` | — | `666.66` |
| `spring.datasource.*` | `MYSQL_HOST`, `MYSQL_DEV_USER`, `MYSQL_DEV_PASS` | localhost / pagamento |
| `spring.rabbitmq.*` | `RABBITMQ_HOST`, `RABBITMQ_USER`, `RABBITMQ_PASS` | localhost / guest |

---

## Estrutura (arquitetura hexagonal)

```
application/
  core/domain     -> PaymentDomain e as regras de transicao de status
  port/in         -> o que entra (StdPayment, StdWebhook, EventConsumer)
  port/out        -> o que sai (PaymentRepository, EventPublisher, StdGateway)
  service         -> casos de uso (PaymentService, WebhookService, GatewayResolver)
adapter/
  in/controller   -> REST
  in/consumer     -> RabbitMQ
  out/repository  -> JPA
  out/publisher   -> RabbitMQ
  out/gateway     -> FakePaymentGateway (a emulacao)
config/           -> RabbitMQ e assinatura de webhook
exception/        -> GlobalExceptionHandler e os tipos de erro
```

As regras de status ficam no dominio: `PaymentDomain.refund()` so aceita
estornar pagamento `APPROVED`, e o estorno e idempotente.

Para plugar um gateway de verdade, basta implementar `StdGateway` e devolver o
enum correspondente em `getGateway()` -- o `GatewayResolver` acha sozinho.
