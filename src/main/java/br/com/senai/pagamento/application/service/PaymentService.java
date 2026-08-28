package br.com.senai.pagamento.application.service;

import br.com.senai.pagamento.adapter.in.controller.request.CreatePaymentRequest;
import br.com.senai.pagamento.adapter.in.controller.request.RefundPaymentRequest;
import br.com.senai.pagamento.adapter.in.controller.response.PaymentDetailResponse;
import br.com.senai.pagamento.adapter.out.publisher.event.PaymentCreatedEvent;
import br.com.senai.pagamento.adapter.out.publisher.event.PaymentRefundedEvent;
import br.com.senai.pagamento.adapter.out.publisher.mapper.PaymentEventMapper;
import br.com.senai.pagamento.application.core.domain.model.PaymentDomain;
import br.com.senai.pagamento.application.core.mapper.PaymentMapper;
import br.com.senai.pagamento.application.port.out.EventPublisher;
import br.com.senai.pagamento.application.port.out.PaymentRepository;
import br.com.senai.pagamento.application.port.out.StdGateway;
import br.com.senai.pagamento.exception.type.PaymentNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentMapper mapper;
    private final PaymentRepository repository;
    private final GatewayResolver gateways;
    private final EventPublisher publisher;
    private final PaymentEventMapper eventMapper;

    @Transactional
    public PaymentDetailResponse createPayment(CreatePaymentRequest data) {
        PaymentDomain payment = mapper.toDomain(data);
        StdGateway gateway = gateways.resolver(payment.getGateway());

        PaymentDomain salvo = repository.save(payment);
        PaymentDomain processado = gateway.processPayment(salvo);
        PaymentDomain atualizado = repository.save(processado);

        PaymentCreatedEvent event = eventMapper.toCreatedEvent(atualizado);
        publisher.publishPaymentCreated(event);

        // Emulacao: o gateway falso devolve um webhook confirmando a cobranca.
        // So depois de persistir, senao o webhook chegaria antes do registro
        // existir com o external_payment_id.
        gateway.emitirCallback(atualizado);

        return mapper.toDetailDTO(atualizado);
    }

    @Transactional(readOnly = true)
    public PaymentDetailResponse findById(UUID paymentId) {
        PaymentDomain payment = buscar(paymentId);
        return mapper.toDetailDTO(payment);
    }

    @Transactional
    public void refundPayment(RefundPaymentRequest data) {
        PaymentDomain payment = buscar(data.paymentId());
        StdGateway gateway = gateways.resolver(payment.getGateway());

        // refund() valida a transicao: so pagamento APPROVED pode ser estornado.
        payment.refund();

        PaymentDomain processado = gateway.processRefund(payment);
        PaymentDomain salvo = repository.save(processado);

        PaymentRefundedEvent event = eventMapper.toRefundedEvent(salvo);
        publisher.publishPaymentRefunded(event);
    }

    private PaymentDomain buscar(UUID paymentId) {
        return repository
                .findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(
                        "Pagamento " + paymentId + " nao encontrado!"
                ));
    }
}
