package br.com.senai.pagamento.adapter.in.controller.response;

import br.com.senai.pagamento.application.core.domain.enums.PaymentGateway;
import br.com.senai.pagamento.application.core.domain.enums.PaymentMethod;
import br.com.senai.pagamento.application.core.domain.enums.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaymentDetailResponse(
        UUID paymentId,
        String businessReference,
        String sourceSystem,
        String serviceName,
        BigDecimal amound,
        PaymentGateway gateway,
        PaymentMethod method,
        String customerName,
        String customerEmail,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
        LocalDateTime createdAt,
        PaymentStatus status,
        String externalPaymentId,
        String qrCode,
        String pixCode,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
        LocalDateTime updatedAt) {
}