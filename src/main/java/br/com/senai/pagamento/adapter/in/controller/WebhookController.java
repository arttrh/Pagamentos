package br.com.senai.pagamento.adapter.in.controller;

import br.com.senai.pagamento.adapter.in.controller.request.FakePaymentData;
import br.com.senai.pagamento.application.port.in.StdWebhook;
import br.com.senai.pagamento.application.service.WebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pagamento/webhooks")
@RequiredArgsConstructor
public class WebhookController implements StdWebhook {
    private final WebhookService service;

    @Override
    public ResponseEntity<Void> webhook(FakePaymentData webhook) {
        //validar a assinatura do webhook do gateway!!!
        service.process(webhook);
        return ResponseEntity.ok().build();
    }
}