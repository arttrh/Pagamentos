package br.com.senai.pagamento;

import br.com.senai.pagamento.application.core.domain.enums.PaymentStatus;
import br.com.senai.pagamento.application.port.out.EventPublisher;
import br.com.senai.pagamento.config.webhook.WebhookSignature;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.ServerSocket;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

/**
 * Testa a emulacao inteira, do jeito que um cliente usaria:
 *
 *   POST /payments  ->  gateway falso devolve PENDING
 *                   ->  gateway assina e posta o webhook de volta (HTTP real)
 *                   ->  webhook confere a assinatura e muda o status
 *   GET  /payments/{id} -> APPROVED
 *
 * Roda com H2 em memoria e sem RabbitMQ (o publisher e mockado).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
class PagamentoEmulacaoTest {

    /** Porta fixa escolhida antes do contexto subir, para montar a URL do callback. */
    private static final int PORTA = portaLivre();

    private static int portaLivre() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException e) {
            throw new IllegalStateException("Nao achei porta livre para o teste!", e);
        }
    }

    @DynamicPropertySource
    static void configurar(DynamicPropertyRegistry registry) {
        registry.add("server.port", () -> PORTA);
        registry.add("pagamento.gateway.fake.callback-enabled", () -> true);
        registry.add("pagamento.gateway.fake.callback-delay", () -> "0s");
        registry.add("pagamento.gateway.fake.callback-url",
                () -> "http://localhost:" + PORTA + "/pagamento/webhooks/fake");
    }

    /** Cliente HTTP que nao lanca excecao em 4xx/5xx, para poder checar o status. */
    private final RestClient rest = RestClient.builder()
            .baseUrl("http://localhost:" + PORTA)
            // Handler que casa com qualquer status e nao faz nada: assim o
            // cliente devolve 4xx/5xx em vez de lancar excecao.
            .defaultStatusHandler(status -> true, (requisicao, resposta) -> {
            })
            .build();

    @Autowired
    private WebhookSignature signature;

    /** Nao ha broker rodando nos testes. */
    @MockitoBean
    private EventPublisher publisher;

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Map<String, Object> corpoDePagamento(String referencia, String valor) {
        return Map.of(
                "businessReference", referencia,
                "sourceSystem", "loja-virtual",
                "serviceName", "assinatura-mensal",
                "amount", valor,
                "gateway", "FAKE",
                "method", "PIX",
                "customerName", "Fulano de Tal",
                "customerEmail", "fulano@exemplo.com",
                "createdAt", LocalDateTime.now().format(FORMATO)
        );
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> criarPagamento(String referencia, String valor) {
        ResponseEntity<Map> resposta = rest.post()
                .uri("/pagamento/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(corpoDePagamento(referencia, valor))
                .retrieve()
                .toEntity(Map.class);

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        return resposta.getBody();
    }

    @SuppressWarnings("unchecked")
    private String statusAtual(String paymentId) {
        ResponseEntity<Map> resposta = rest.get()
                .uri("/pagamento/payments/" + paymentId)
                .retrieve()
                .toEntity(Map.class);

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        return (String) resposta.getBody().get("status");
    }

    /** Espera o webhook assincrono chegar e mudar o status. */
    private void aguardarStatus(String paymentId, PaymentStatus esperado) {
        long limite = System.currentTimeMillis() + Duration.ofSeconds(10).toMillis();
        String ultimo = null;
        while (System.currentTimeMillis() < limite) {
            ultimo = statusAtual(paymentId);
            if (esperado.name().equals(ultimo)) {
                return;
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        fail("Esperava status " + esperado + " mas ficou em " + ultimo);
    }

    @Test
    void criaPagamentoEOGatewayAprovaViaWebhook() {
        Map<String, Object> criado = criarPagamento("REF-APROVA-" + UUID.randomUUID(), "199.90");

        String paymentId = (String) criado.get("paymentId");
        assertNotNull(paymentId);
        assertEquals("PENDING", criado.get("status"), "o gateway nao deve aprovar na hora");
        assertNotNull(criado.get("externalPaymentId"));

        aguardarStatus(paymentId, PaymentStatus.APPROVED);

        // O evento de aprovacao tambem foi publicado.
        verify(publisher, timeout(5000)).publishPaymentApproved(any());
    }

    @Test
    void valorDeRecusaFazOGatewayRecusar() {
        // 666.66 e o valor configurado em pagamento.gateway.fake.valor-recusa.
        Map<String, Object> criado = criarPagamento("REF-RECUSA-" + UUID.randomUUID(), "666.66");
        String paymentId = (String) criado.get("paymentId");

        aguardarStatus(paymentId, PaymentStatus.REJECTED);
    }

    @Test
    void estornaPagamentoAprovado() {
        Map<String, Object> criado = criarPagamento("REF-ESTORNO-" + UUID.randomUUID(), "50.00");
        String paymentId = (String) criado.get("paymentId");
        aguardarStatus(paymentId, PaymentStatus.APPROVED);

        ResponseEntity<Void> resposta = rest.post()
                .uri("/pagamento/payments/refund")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("paymentId", paymentId, "motivo", "cliente desistiu"))
                .retrieve()
                .toBodilessEntity();

        assertEquals(HttpStatus.ACCEPTED, resposta.getStatusCode());
        assertEquals("REFUNDED", statusAtual(paymentId));
    }

    @Test
    void naoEstornaPagamentoRecusado() {
        // 666.66 e recusado pelo gateway falso; recusado nao pode ser estornado.
        Map<String, Object> criado = criarPagamento("REF-SEM-ESTORNO-" + UUID.randomUUID(), "666.66");
        String paymentId = (String) criado.get("paymentId");
        aguardarStatus(paymentId, PaymentStatus.REJECTED);

        ResponseEntity<Map> resposta = rest.post()
                .uri("/pagamento/payments/refund")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("paymentId", paymentId))
                .retrieve()
                .toEntity(Map.class);

        assertEquals(HttpStatus.CONFLICT, resposta.getStatusCode());
        assertEquals("REJECTED", statusAtual(paymentId), "o status nao pode ter mudado");
    }

    @Test
    void gatewaySemImplementacaoDa422() {
        Map<String, Object> corpo = new java.util.HashMap<>(
                corpoDePagamento("REF-MP-" + UUID.randomUUID(), "10.00")
        );
        corpo.put("gateway", "MERCADO_PAGO");

        ResponseEntity<Map> resposta = rest.post()
                .uri("/pagamento/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(corpo)
                .retrieve()
                .toEntity(Map.class);

        // 422 -- o enum mudou de nome entre versoes, entao comparo o codigo.
        assertEquals(422, resposta.getStatusCode().value());
    }

    @Test
    void pagamentoInexistenteDa404() {
        ResponseEntity<Map> resposta = rest.get()
                .uri("/pagamento/payments/" + UUID.randomUUID())
                .retrieve()
                .toEntity(Map.class);

        assertEquals(HttpStatus.NOT_FOUND, resposta.getStatusCode());
    }

    @Test
    void corpoInvalidoDa400() {
        ResponseEntity<Map> resposta = rest.post()
                .uri("/pagamento/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("businessReference", "", "customerEmail", "nao-e-email"))
                .retrieve()
                .toEntity(Map.class);

        assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
    }

    @Test
    void webhookSemAssinaturaDa401() {
        ResponseEntity<Map> resposta = postarWebhook(
                "{\"externalPaymentId\":\"fake_x\",\"status\":\"APPROVED\"}", null
        );
        assertEquals(HttpStatus.UNAUTHORIZED, resposta.getStatusCode());
    }

    @Test
    void webhookComAssinaturaErradaDa401() {
        ResponseEntity<Map> resposta = postarWebhook(
                "{\"externalPaymentId\":\"fake_x\",\"status\":\"APPROVED\"}", "ff".repeat(32)
        );
        assertEquals(HttpStatus.UNAUTHORIZED, resposta.getStatusCode());
    }

    @Test
    void webhookAdulteradoDepoisDeAssinadoDa401() {
        String original = "{\"externalPaymentId\":\"fake_x\",\"status\":\"APPROVED\"}";
        String assinatura = signature.assinar(original);
        String adulterado = original.replace("APPROVED", "REFUNDED");

        assertEquals(HttpStatus.UNAUTHORIZED, postarWebhook(adulterado, assinatura).getStatusCode());
    }

    @Test
    void webhookAssinadoParaPagamentoInexistenteDa404() {
        String payload = "{\"externalPaymentId\":\"fake_nao_existe\",\"status\":\"APPROVED\"}";
        ResponseEntity<Map> resposta = postarWebhook(payload, signature.assinar(payload));

        assertEquals(HttpStatus.NOT_FOUND, resposta.getStatusCode());
    }

    @SuppressWarnings("unchecked")
    private ResponseEntity<Map> postarWebhook(String payload, String assinatura) {
        return rest.post()
                .uri("/pagamento/webhooks/fake")
                .contentType(MediaType.APPLICATION_JSON)
                .headers(headers -> {
                    if (assinatura != null) {
                        headers.add(WebhookSignature.HEADER, assinatura);
                    }
                })
                .body(payload)
                .retrieve()
                .toEntity(Map.class);
    }
}
