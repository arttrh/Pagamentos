package br.com.senai.pagamento.adapter.out.gateway.fakepayment;

import br.com.senai.pagamento.adapter.in.controller.request.FakePaymentData;
import br.com.senai.pagamento.config.webhook.WebhookSignature;
import tools.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestClient;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Emula a chamada de volta do gateway.
 *
 * Um gateway de verdade responde a cobranca de forma assincrona: aceita o
 * pedido, devolve PENDING e algum tempo depois bate no webhook da loja dizendo
 * se aprovou ou recusou. Esta classe faz exatamente isso -- monta o payload,
 * assina com HMAC e faz o POST no nosso proprio endpoint de webhook.
 */
@Component
public class FakeGatewayCallbackSender {

    private static final Logger log = LoggerFactory.getLogger(FakeGatewayCallbackSender.class);

    private final FakeGatewayProperties properties;
    private final WebhookSignature signature;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;
    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor(tarefa -> {
                Thread thread = new Thread(tarefa, "fake-gateway-callback");
                thread.setDaemon(true);
                return thread;
            });

    public FakeGatewayCallbackSender(
            FakeGatewayProperties properties,
            WebhookSignature signature,
            ObjectMapper objectMapper) {
        this.properties = properties;
        this.signature = signature;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.create();
    }

    /** Agenda o callback para daqui a pouco, sem segurar a resposta da API. */
    public void agendar(FakePaymentData dados) {
        if (!properties.callbackEnabled()) {
            log.debug("Callback do gateway falso desligado; nada a enviar.");
            return;
        }

        // O webhook procura o pagamento pelo external_payment_id, entao so pode
        // sair depois que a transacao que gravou o pagamento tiver commitado --
        // senao o callback chega antes da linha existir no banco.
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            agendarEnvio(dados);
                        }
                    }
            );
            return;
        }
        agendarEnvio(dados);
    }

    private void agendarEnvio(FakePaymentData dados) {
        long atraso = properties.callbackDelay().toMillis();
        scheduler.schedule(() -> enviar(dados), atraso, TimeUnit.MILLISECONDS);
    }

    /** Envio propriamente dito -- separado para poder ser chamado direto no teste. */
    public void enviar(FakePaymentData dados) {
        try {
            String payload = objectMapper.writeValueAsString(dados);
            String assinatura = signature.assinar(payload);

            restClient.post()
                    .uri(properties.callbackUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(WebhookSignature.HEADER, assinatura)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            log.info("Webhook do gateway falso entregue: pagamento {} -> {}",
                    dados.paymentId(), dados.status());
        } catch (Exception e) {
            // O callback e emulacao: se falhar, o pagamento continua PENDING.
            log.warn("Falha ao entregar o webhook do gateway falso: {}", e.getMessage());
        }
    }

    @PreDestroy
    void encerrar() {
        scheduler.shutdownNow();
    }
}
