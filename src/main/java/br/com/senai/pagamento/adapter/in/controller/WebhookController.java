package br.com.senai.pagamento.adapter.in.controller;

import br.com.senai.pagamento.adapter.in.controller.request.FakePaymentData;
import br.com.senai.pagamento.application.port.in.StdWebhook;
import br.com.senai.pagamento.application.service.WebhookService;
import br.com.senai.pagamento.config.webhook.WebhookSignature;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pagamento/webhooks")
@RequiredArgsConstructor
public class WebhookController implements StdWebhook {

    private final WebhookService service;
    private final WebhookSignature signature;
    private final ObjectMapper objectMapper;

    /**
     * Recebe a notificacao do gateway falso.
     *
     * O corpo chega como String (e nao ja desserializado) porque a assinatura
     * precisa ser conferida sobre os bytes exatos que o gateway assinou.
     */
    @Override
    @PostMapping("/fake")
    public ResponseEntity<Void> webhook(
            @RequestHeader(name = WebhookSignature.HEADER, required = false) String assinatura,
            @RequestBody String payload) {

        signature.validar(payload, assinatura);

        FakePaymentData dados;
        try {
            dados = objectMapper.readValue(payload, FakePaymentData.class);
        } catch (JacksonException e) {
            throw new IllegalArgumentException("Corpo do webhook nao e um JSON valido!");
        }

        service.process(dados);
        return ResponseEntity.ok().build();
    }
}
