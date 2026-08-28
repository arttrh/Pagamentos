package br.com.senai.pagamento.config;

import br.com.senai.pagamento.config.webhook.WebhookSignature;
import br.com.senai.pagamento.exception.type.InvalidWebhookSignatureException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WebhookSignatureTest {

    private final WebhookSignature signature = new WebhookSignature("segredo-de-teste");

    private static final String PAYLOAD = "{\"paymentId\":\"abc\",\"status\":\"APPROVED\"}";

    @Test
    void assinaturaEEstavelParaOMesmoCorpo() {
        assertEquals(signature.assinar(PAYLOAD), signature.assinar(PAYLOAD));
    }

    @Test
    void corposDiferentesGeramAssinaturasDiferentes() {
        assertNotEquals(signature.assinar(PAYLOAD), signature.assinar(PAYLOAD + " "));
    }

    @Test
    void segredosDiferentesGeramAssinaturasDiferentes() {
        WebhookSignature outro = new WebhookSignature("outro-segredo");
        assertNotEquals(signature.assinar(PAYLOAD), outro.assinar(PAYLOAD));
    }

    @Test
    void aceitaAssinaturaCorreta() {
        String assinatura = signature.assinar(PAYLOAD);
        assertDoesNotThrow(() -> signature.validar(PAYLOAD, assinatura));
    }

    @Test
    void recusaAssinaturaErrada() {
        assertThrows(
                InvalidWebhookSignatureException.class,
                () -> signature.validar(PAYLOAD, "aa".repeat(32))
        );
    }

    @Test
    void recusaCorpoAdulterado() {
        String assinatura = signature.assinar(PAYLOAD);
        String adulterado = PAYLOAD.replace("APPROVED", "REJECTED");

        assertThrows(
                InvalidWebhookSignatureException.class,
                () -> signature.validar(adulterado, assinatura)
        );
    }

    @Test
    void recusaAssinaturaAusente() {
        assertThrows(
                InvalidWebhookSignatureException.class,
                () -> signature.validar(PAYLOAD, null)
        );
        assertThrows(
                InvalidWebhookSignatureException.class,
                () -> signature.validar(PAYLOAD, "  ")
        );
    }

    @Test
    void naoAceitaSegredoVazio() {
        assertThrows(IllegalStateException.class, () -> new WebhookSignature(""));
    }
}
