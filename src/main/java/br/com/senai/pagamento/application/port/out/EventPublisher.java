package br.com.senai.pagamento.application.port.out;

import br.com.senai.pagamento.adapter.out.publisher.event.*;

public interface EventPublisher {
    void publishPaymentCreated(PaymentCreatedEvent event);

    void publishPaymentApproved(PaymentApprovedEvent event);

    void publishPaymentRejected(PaymentRejectedEvent event);

    void publishPaymentCancelled(PaymentCancelledEvent event);

    void publishPaymentRefunded(PaymentRefundedEvent event);
}