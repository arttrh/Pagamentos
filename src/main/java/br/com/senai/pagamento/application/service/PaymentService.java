package br.com.senai.pagamento.application.service;

import br.com.senai.pagamento.adapter.in.controller.request.CreatePaymentRequest;
import br.com.senai.pagamento.adapter.in.controller.request.RefundPaymentRequest;
import br.com.senai.pagamento.adapter.in.controller.response.PaymentDetailResponse;
import br.com.senai.pagamento.adapter.out.publisher.event.PaymentCreatedEvent;
import br.com.senai.pagamento.adapter.out.publisher.mapper.PaymentEventMapper;
import br.com.senai.pagamento.application.core.domain.model.PaymentDomain;
import br.com.senai.pagamento.application.core.mapper.PaymentMapper;
import br.com.senai.pagamento.application.port.out.EventPublisher;
import br.com.senai.pagamento.application.port.out.PaymentRepository;
import br.com.senai.pagamento.application.port.out.StdGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentMapper mapper;
    private final PaymentRepository repository;
    private final StdGateway gateway;
    private final EventPublisher publisher;
    private final PaymentEventMapper eventMapper;

    public PaymentDetailResponse createPayment(CreatePaymentRequest data) {
        PaymentDomain payment = mapper.toDomain(data);
        PaymentDomain saved = repository.save(payment);
        PaymentDomain created = gateway.processPayment(saved);
        PaymentDomain updated = repository.save(created);
        PaymentCreatedEvent event = eventMapper.toCreatedEvent(updated);
        publisher.publishPaymentCreated(event);
        return mapper.toDetailDTO(updated);
    }

    public void refundPayment(RefundPaymentRequest data) {
    }
}