package br.com.senai.pagamento.adapter.out.publisher.event;

import java.util.UUID;

public record PaymentApprovedEvent(
        UUID paymentId,
        String businessReference) {
}