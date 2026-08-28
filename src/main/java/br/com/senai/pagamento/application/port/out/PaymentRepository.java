package br.com.senai.pagamento.application.port.out;

import br.com.senai.pagamento.application.core.domain.model.PaymentDomain;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {

    PaymentDomain save(PaymentDomain payment);

    Optional<PaymentDomain> findById(UUID paymentId);

    Optional<PaymentDomain> findByExternalPaymentId(String externalPaymentId);
}
