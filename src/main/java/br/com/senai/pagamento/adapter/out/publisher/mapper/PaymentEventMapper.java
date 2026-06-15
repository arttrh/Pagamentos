package br.com.senai.pagamento.adapter.out.publisher.mapper;

import br.com.senai.pagamento.adapter.out.publisher.event.*;
import br.com.senai.pagamento.application.core.domain.model.PaymentDomain;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventMapper {
    public PaymentCreatedEvent toCreatedEvent(PaymentDomain domain) {
        return new PaymentCreatedEvent(
                domain.getPaymentId(),
                domain.getBusinessReference()
        );
    }

    public PaymentApprovedEvent toApprovedEvent(PaymentDomain domain) {
        return new PaymentApprovedEvent(
                domain.getPaymentId(),
                domain.getBusinessReference()
        );
    }

    public PaymentRejectedEvent toRejectedEvent(PaymentDomain domain) {
        return new PaymentRejectedEvent(
                domain.getPaymentId(),
                domain.getBusinessReference()
        );
    }

    public PaymentCancelledEvent toCancelledEvent(PaymentDomain domain) {
        return new PaymentCancelledEvent(
                domain.getPaymentId(),
                domain.getBusinessReference()
        );
    }

    public PaymentRefundedEvent toRefundedEvent(PaymentDomain domain) {
        return new PaymentRefundedEvent(
                domain.getPaymentId(),
                domain.getBusinessReference()
        );
    }
}