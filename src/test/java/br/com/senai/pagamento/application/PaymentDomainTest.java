package br.com.senai.pagamento.application;

import br.com.senai.pagamento.application.core.domain.enums.PaymentGateway;
import br.com.senai.pagamento.application.core.domain.enums.PaymentMethod;
import br.com.senai.pagamento.application.core.domain.enums.PaymentStatus;
import br.com.senai.pagamento.application.core.domain.model.PaymentDomain;
import br.com.senai.pagamento.exception.type.InvalidPaymentStateException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentDomainTest {

    private PaymentDomain pagamento(PaymentStatus status) {
        return new PaymentDomain(
                UUID.randomUUID(),
                "REF-1",
                "loja",
                "assinatura",
                new BigDecimal("100.00"),
                PaymentGateway.FAKE,
                PaymentMethod.PIX,
                "Fulano",
                "fulano@exemplo.com",
                LocalDateTime.now(),
                status,
                "fake_123",
                null,
                null,
                LocalDateTime.now()
        );
    }

    @Test
    void aprovarMudaStatusEData() {
        PaymentDomain pagamento = pagamento(PaymentStatus.PENDING);
        pagamento.approve();

        assertEquals(PaymentStatus.APPROVED, pagamento.getStatus());
        assertNotNull(pagamento.getUpdatedAt());
    }

    @Test
    void recusarMudaStatus() {
        PaymentDomain pagamento = pagamento(PaymentStatus.PENDING);
        pagamento.reject();

        assertEquals(PaymentStatus.REJECTED, pagamento.getStatus());
    }

    @Test
    void estornaApenasPagamentoAprovado() {
        PaymentDomain aprovado = pagamento(PaymentStatus.APPROVED);
        aprovado.refund();

        assertEquals(PaymentStatus.REFUNDED, aprovado.getStatus());
    }

    @Test
    void naoEstornaPagamentoPendente() {
        PaymentDomain pendente = pagamento(PaymentStatus.PENDING);

        InvalidPaymentStateException erro = assertThrows(
                InvalidPaymentStateException.class,
                pendente::refund
        );
        assertEquals(PaymentStatus.PENDING, pendente.getStatus());
        assertNotNull(erro.getMessage());
    }

    @Test
    void naoEstornaPagamentoRecusado() {
        PaymentDomain recusado = pagamento(PaymentStatus.REJECTED);
        assertThrows(InvalidPaymentStateException.class, recusado::refund);
    }

    @Test
    void estornoEIdempotente() {
        PaymentDomain estornado = pagamento(PaymentStatus.REFUNDED);
        estornado.refund();

        assertEquals(PaymentStatus.REFUNDED, estornado.getStatus());
    }

    @Test
    void initializePreencheDadosDoGateway() {
        PaymentDomain pagamento = pagamento(PaymentStatus.PENDING);
        LocalDateTime agora = LocalDateTime.now();
        pagamento.initialize(PaymentStatus.PENDING, "fake_abc", "qr", "pix", agora);

        assertEquals("fake_abc", pagamento.getExternalPaymentId());
        assertEquals("qr", pagamento.getQrCode());
        assertEquals("pix", pagamento.getPixCode());
        assertEquals(agora, pagamento.getUpdatedAt());
    }
}
