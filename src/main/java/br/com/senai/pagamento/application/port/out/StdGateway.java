package br.com.senai.pagamento.application.port.out;

import br.com.senai.pagamento.application.core.domain.enums.PaymentGateway;
import br.com.senai.pagamento.application.core.domain.model.PaymentDomain;

public interface StdGateway {

    /** Qual gateway esta implementacao atende. */
    PaymentGateway getGateway();

    PaymentDomain processPayment(PaymentDomain domain);

    PaymentDomain processRefund(PaymentDomain domain);

    /**
     * Chamado depois que o pagamento ja foi persistido.
     *
     * Num gateway de verdade nao ha nada a fazer aqui: e ele quem chama o nosso
     * webhook quando a cobranca muda de status. O gateway falso usa este gancho
     * para emular essa chamada de volta.
     */
    default void emitirCallback(PaymentDomain domain) {
        // no-op
    }
}
