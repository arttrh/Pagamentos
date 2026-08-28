package br.com.senai.pagamento.exception.type;

/** Transicao de status que o pagamento nao permite (ex.: estornar um PENDING). */
public class InvalidPaymentStateException extends RuntimeException {
    public InvalidPaymentStateException(String message) {
        super(message);
    }
}
