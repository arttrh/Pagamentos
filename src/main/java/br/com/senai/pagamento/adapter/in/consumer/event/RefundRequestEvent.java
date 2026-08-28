package br.com.senai.pagamento.adapter.in.consumer.event;

import java.util.UUID;

public record RefundRequestEvent(
        UUID paymentId,
        String motivo) {
}
