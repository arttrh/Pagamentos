package br.com.senai.pagamento.adapter.out.publisher.event;

import java.util.UUID;

public record PaymentCreatedEvent(
        UUID paymentId,
        String businessReference) {
}