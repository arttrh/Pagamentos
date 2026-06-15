package br.com.senai.pagamento.adapter.out.publisher;

import br.com.senai.pagamento.adapter.out.publisher.event.*;
import br.com.senai.pagamento.application.port.out.EventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventPublisherImpl implements EventPublisher {
    private final RabbitTemplate rabbitTemplate;

    @Override
    public void publishPaymentCreated(
            PaymentCreatedEvent event) {
        rabbitTemplate.convertAndSend(
                "payment.events",
                "payment.created",
                event
        );
    }

    @Override
    public void publishPaymentApproved(
            PaymentApprovedEvent event) {
        rabbitTemplate.convertAndSend(
                "payment.events",
                "payment.approved",
                event
        );
    }

    @Override
    public void publishPaymentRejected(
            PaymentRejectedEvent event) {
        rabbitTemplate.convertAndSend(
                "payment.events",
                "payment.rejected",
                event
        );
    }

    @Override
    public void publishPaymentCancelled(
            PaymentCancelledEvent event) {
        rabbitTemplate.convertAndSend(
                "payment.events",
                "payment.cancelled",
                event
        );
    }

    @Override
    public void publishPaymentRefunded(
            PaymentRefundedEvent event) {
        rabbitTemplate.convertAndSend(
                "payment.events",
                "payment.refunded",
                event
        );
    }
}