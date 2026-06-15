package br.com.senai.pagamento.adapter.in.consumer;

import br.com.senai.pagamento.adapter.in.consumer.event.PaymentRequestEvent;
import br.com.senai.pagamento.adapter.in.consumer.event.RefundRequestEvent;
import br.com.senai.pagamento.adapter.in.controller.request.CreatePaymentRequest;
import br.com.senai.pagamento.application.core.mapper.PaymentMapper;
import br.com.senai.pagamento.application.port.in.EventConsumer;
import br.com.senai.pagamento.application.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventConsumerImpl implements EventConsumer {
    private final PaymentMapper mapper;
    private final PaymentService service;

    @Override
    @RabbitListener(queues = "payment-request")
    public void paymentConsume(PaymentRequestEvent event) {
        CreatePaymentRequest request = mapper.toCreateDTO(event);
        service.createPayment(request);
    }

    @Override
    public void refundConsume(RefundRequestEvent event) {

    }
}