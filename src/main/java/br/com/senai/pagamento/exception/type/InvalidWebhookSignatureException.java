package br.com.senai.pagamento.exception.type;

/** Webhook chegou sem assinatura ou com assinatura que nao confere. */
public class InvalidWebhookSignatureException extends RuntimeException {
    public InvalidWebhookSignatureException(String message) {
        super(message);
    }
}
