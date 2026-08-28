package br.com.senai.pagamento.adapter.in.consumer;

import br.com.senai.pagamento.adapter.in.consumer.event.PaymentRequestEvent;
import br.com.senai.pagamento.adapter.in.consumer.event.RefundRequestEvent;
import br.com.senai.pagamento.adapter.in.controller.request.CreatePaymentRequest;
import br.com.senai.pagamento.adapter.in.controller.request.RefundPaymentRequest;
import br.com.senai.pagamento.application.core.mapper.PaymentMapper;
import br.com.senai.pagamento.application.port.in.EventConsumer;
import br.com.senai.pagamento.application.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventConsumerImpl implements EventConsumer {

    private static final Logger log = LoggerFactory.getLogger(EventConsumerImpl.class);

    private final PaymentMapper mapper;
    private final PaymentService service;

    @Override
    @RabbitListener(queues = "payment-request")
    public void paymentConsume(PaymentRequestEvent event) {
        log.info("Pedido de pagamento recebido: {}", event.businessReference());
        CreatePaymentRequest request = mapper.toCreateDTO(event);
        service.createPayment(request);
    }

    @Override
    @RabbitListener(queues = "refund-request")
    public void refundConsume(RefundRequestEvent event) {
        log.info("Pedido de estorno recebido: {}", event.paymentId());
        service.refundPayment(new RefundPaymentRequest(event.paymentId(), event.motivo()));
    }
}
