package br.com.senai.pagamento.adapter.out.gateway.fakepayment;

import br.com.senai.pagamento.adapter.in.controller.request.FakePaymentData;
import br.com.senai.pagamento.application.core.domain.enums.PaymentGateway;
import br.com.senai.pagamento.application.core.domain.enums.PaymentStatus;
import br.com.senai.pagamento.application.core.domain.model.PaymentDomain;
import br.com.senai.pagamento.application.port.out.StdGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Gateway de mentira usado para emular o ciclo de vida de uma cobranca.
 *
 * processPayment devolve o pagamento como PENDING (igual a um gateway real,
 * que nao aprova na hora) e emitirCallback agenda o webhook que vai dizer se
 * a cobranca foi aprovada ou recusada.
 */
@Component
@RequiredArgsConstructor
public class FakePaymentGateway implements StdGateway {

    private final FakeGatewayProperties properties;
    private final FakeGatewayCallbackSender callbackSender;

    @Override
    public PaymentGateway getGateway() {
        return PaymentGateway.FAKE;
    }

    @Override
    public PaymentDomain processPayment(PaymentDomain domain) {
        domain.initialize(
                PaymentStatus.PENDING,
                "fake_" + UUID.randomUUID(),
                "qr-code-fake",
                "pix-code-fake",
                LocalDateTime.now()
        );
        return domain;
    }

    @Override
    public void emitirCallback(PaymentDomain domain) {
        callbackSender.agendar(new FakePaymentData(
                domain.getPaymentId(),
                domain.getBusinessReference(),
                decidir(domain),
                domain.getExternalPaymentId()
        ));
    }

    @Override
    public PaymentDomain processRefund(PaymentDomain domain) {
        // Um gateway real faria a chamada de estorno aqui. Como e emulacao, o
        // estorno e aceito na hora -- o status ja foi mudado no dominio.
        return domain;
    }

    /**
     * Regra da emulacao: recusa o valor configurado em
     * pagamento.gateway.fake.valor-recusa, aprova o resto.
     *
     * E deterministico de proposito -- da para demonstrar o caminho de recusa
     * sem depender de sorte, e os testes nao ficam intermitentes.
     */
    private PaymentStatus decidir(PaymentDomain domain) {
        BigDecimal valorRecusa = properties.valorRecusa();
        boolean recusar = valorRecusa != null
                && domain.getAmount() != null
                && domain.getAmount().compareTo(valorRecusa) == 0;

        return recusar ? PaymentStatus.REJECTED : PaymentStatus.APPROVED;
    }
}
