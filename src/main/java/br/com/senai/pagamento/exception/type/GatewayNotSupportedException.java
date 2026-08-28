package br.com.senai.pagamento.exception.type;

/** Pagamento pediu um gateway que ainda nao tem implementacao. */
public class GatewayNotSupportedException extends RuntimeException {
    public GatewayNotSupportedException(String message) {
        super(message);
    }
}
