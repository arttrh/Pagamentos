package br.com.senai.pagamento.application.core.mapper;

import br.com.senai.pagamento.adapter.in.consumer.event.PaymentRequestEvent;
import br.com.senai.pagamento.adapter.in.controller.request.CreatePaymentRequest;
import br.com.senai.pagamento.adapter.in.controller.response.PaymentDetailResponse;
import br.com.senai.pagamento.application.core.domain.enums.PaymentStatus;
import br.com.senai.pagamento.application.core.domain.model.PaymentDomain;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class PaymentMapper {
    public PaymentDomain toDomain(CreatePaymentRequest data) {
        return new PaymentDomain(
                null,
                data.businessReference(),
                data.sourceSystem(),
                data.serviceName(),
                data.amount(),
                data.gateway(),
                data.method(),
                data.customerName(),
                data.customerEmail(),
                data.createdAt(),
                PaymentStatus.PENDING,
                null,
                null,
                null,
                LocalDateTime.now()
        );
    }

    public PaymentDetailResponse toDetailDTO(PaymentDomain domain) {
        return new PaymentDetailResponse(
                domain.getPaymentId(),
                domain.getBusinessReference(),
                domain.getSourceSystem(),
                domain.getServiceName(),
                domain.getAmount(),
                domain.getGateway(),
                domain.getMethod(),
                domain.getCustomerName(),
                domain.getCustomerEmail(),
                domain.getCreatedAt(),
                domain.getStatus(),
                domain.getExternalPaymentId(),
                domain.getQrCode(),
                domain.getPixCode(),
                domain.getUpdatedAt()
        );
    }

    public CreatePaymentRequest toCreateDTO(PaymentRequestEvent event) {
        return new CreatePaymentRequest(
                event.businessReference(),
                event.sourceSystem(),
                event.serviceName(),
                event.amount(),
                event.gateway(),
                event.method(),
                event.customerName(),
                event.customerEmail(),
                event.createdAt()
        );
    }
}