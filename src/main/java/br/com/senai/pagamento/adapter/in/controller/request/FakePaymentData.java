package br.com.senai.pagamento.adapter.in.controller.request;

import br.com.senai.pagamento.application.core.domain.enums.PaymentStatus;

import java.util.UUID;

public record FakePaymentData(
        UUID paymentId,
        String businessReference,
        PaymentStatus status,
        String externalPaymentId) {
}