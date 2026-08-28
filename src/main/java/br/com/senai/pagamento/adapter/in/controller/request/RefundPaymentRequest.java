package br.com.senai.pagamento.adapter.in.controller.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RefundPaymentRequest(
        @NotNull
        UUID paymentId,

        /** Motivo do estorno; opcional, so para registro. */
        String motivo) {
}
