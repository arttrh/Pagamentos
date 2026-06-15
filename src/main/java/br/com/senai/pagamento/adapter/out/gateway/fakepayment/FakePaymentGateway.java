package br.com.senai.pagamento.adapter.out.gateway.fakepayment;

import br.com.senai.pagamento.application.core.domain.enums.PaymentGateway;
import br.com.senai.pagamento.application.core.domain.enums.PaymentStatus;
import br.com.senai.pagamento.application.core.domain.model.PaymentDomain;
import br.com.senai.pagamento.application.port.out.StdGateway;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class FakePaymentGateway implements StdGateway {
    @Override
    public PaymentGateway getGateway() {
        return PaymentGateway.FAKE;
    }

    @Override
    public PaymentDomain processPayment(PaymentDomain domain) {
        domain.initialize(
                PaymentStatus.PENDING,
                UUID.randomUUID().toString(),
                "qr-code-fake",
                "pix-code-fake",
                LocalDateTime.now()
        );
        return domain;
    }

    @Override
    public PaymentDomain processRefund(PaymentDomain domain) {
        return null;
    }
}