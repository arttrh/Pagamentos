package br.com.senai.pagamento.application.port.in;

import br.com.senai.pagamento.adapter.in.controller.request.FakePaymentData;
import org.springframework.http.ResponseEntity;

public interface StdWebhook {
    ResponseEntity<Void> webhook(FakePaymentData webhook);
}