package br.com.senai.pagamento.application.port.in;

import org.springframework.http.ResponseEntity;

public interface StdWebhook {

    /**
     * @param assinatura header HMAC enviado pelo gateway
     * @param payload    corpo cru da requisicao (a assinatura e calculada sobre ele)
     */
    ResponseEntity<Void> webhook(String assinatura, String payload);
}
