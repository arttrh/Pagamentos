package br.com.senai.pagamento.application.service;

import br.com.senai.pagamento.adapter.in.controller.request.FakePaymentData;
import br.com.senai.pagamento.adapter.out.publisher.event.PaymentApprovedEvent;
import br.com.senai.pagamento.adapter.out.publisher.event.PaymentCancelledEvent;
import br.com.senai.pagamento.adapter.out.publisher.event.PaymentRefundedEvent;
import br.com.senai.pagamento.adapter.out.publisher.event.PaymentRejectedEvent;
import br.com.senai.pagamento.adapter.out.publisher.mapper.PaymentEventMapper;
import br.com.senai.pagamento.application.core.domain.enums.PaymentStatus;
import br.com.senai.pagamento.application.core.domain.model.PaymentDomain;
import br.com.senai.pagamento.application.port.out.EventPublisher;
import br.com.senai.pagamento.application.port.out.PaymentRepository;
import br.com.senai.pagamento.exception.type.PaymentNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WebhookService {

    private static final Logger log = LoggerFactory.getLogger(WebhookService.class);

    private final PaymentRepository repository;
    private final PaymentEventMapper eventMapper;
    private final EventPublisher publisher;

    @Transactional
    public void process(FakePaymentData webhook) {
        String externalPaymentId = webhook.externalPaymentId();
        PaymentDomain payment = repository
                .findByExternalPaymentId(externalPaymentId)
                .orElseThrow(() ->
                        new PaymentNotFoundException("ID externo do pagamento informado não existe!")
                );
        PaymentStatus status = webhook.status();
        switch (status) {
            case APPROVED -> {
                payment.approve();
                PaymentDomain approved = repository.save(payment);
                PaymentApprovedEvent approvedEvent = eventMapper.toApprovedEvent(approved);
                publisher.publishPaymentApproved(approvedEvent);
            }
            case REJECTED -> {
                payment.reject();
                PaymentDomain rejected = repository.save(payment);
                PaymentRejectedEvent rejectedEvent = eventMapper.toRejectedEvent(rejected);
                publisher.publishPaymentRejected(rejectedEvent);
            }
            case CANCELLED -> {
                payment.cancel();
                PaymentDomain cancelled = repository.save(payment);
                PaymentCancelledEvent cancelledEvent = eventMapper.toCancelledEvent(cancelled);
                publisher.publishPaymentCancelled(cancelledEvent);
            }
            case REFUNDED -> {
                payment.refund();
                PaymentDomain refunded = repository.save(payment);
                PaymentRefundedEvent refundedEvent = eventMapper.toRefundedEvent(refunded);
                publisher.publishPaymentRefunded(refundedEvent);
            }
            case PENDING -> log.debug(
                    "Webhook de pagamento {} chegou como PENDING; nada a fazer.",
                    payment.getPaymentId()
            );
        }
    }
}