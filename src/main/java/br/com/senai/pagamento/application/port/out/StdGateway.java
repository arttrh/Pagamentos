package br.com.senai.pagamento.application.port.out;

import br.com.senai.pagamento.application.core.domain.enums.PaymentGateway;
import br.com.senai.pagamento.application.core.domain.model.PaymentDomain;

public interface StdGateway {
    PaymentGateway getGateway();

    PaymentDomain processPayment(PaymentDomain domain);

    PaymentDomain processRefund(PaymentDomain domain);
}