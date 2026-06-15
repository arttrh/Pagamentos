package br.com.senai.pagamento.application.port.out;

import br.com.senai.pagamento.application.core.domain.model.PaymentDomain;

import java.util.Optional;

public interface PaymentRepository {
    PaymentDomain save(PaymentDomain payment);

    Optional<PaymentDomain> findByExternalPaymentId(String externalPaymentId);
}