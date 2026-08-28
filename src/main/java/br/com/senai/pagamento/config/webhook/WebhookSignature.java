package br.com.senai.pagamento.config.webhook;

import br.com.senai.pagamento.exception.type.InvalidWebhookSignatureException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Assina e confere webhooks com HMAC-SHA256, que e como Stripe, Mercado Pago e
 * afins garantem que a notificacao veio mesmo do gateway.
 *
 * A assinatura e calculada sobre o corpo **cru** da requisicao: se ela fosse
 * calculada sobre o objeto ja desserializado, qualquer diferenca de
 * formatacao do JSON mudaria o resultado.
 */
@Component
public class WebhookSignature {

    public static final String HEADER = "X-Webhook-Signature";

    private static final String ALGORITMO = "HmacSHA256";

    private final byte[] segredo;

    public WebhookSignature(@Value("${pagamento.webhook.secret}") String segredo) {
        if (segredo == null || segredo.isBlank()) {
            throw new IllegalStateException(
                    "pagamento.webhook.secret nao pode ser vazio!"
            );
        }
        this.segredo = segredo.getBytes(StandardCharsets.UTF_8);
    }

    /** Gera a assinatura hexadecimal do corpo. */
    public String assinar(String payload) {
        try {
            Mac mac = Mac.getInstance(ALGORITMO);
            mac.init(new SecretKeySpec(segredo, ALGORITMO));
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("Falha ao assinar o webhook!", e);
        }
    }

    /**
     * Confere a assinatura recebida.
     *
     * @throws InvalidWebhookSignatureException se estiver ausente ou errada.
     */
    public void validar(String payload, String assinaturaRecebida) {
        if (assinaturaRecebida == null || assinaturaRecebida.isBlank()) {
            throw new InvalidWebhookSignatureException(
                    "Header " + HEADER + " ausente!"
            );
        }
        String esperada = assinar(payload);

        // Comparacao em tempo constante: um equals() comum vaza, pelo tempo de
        // resposta, quantos caracteres iniciais o atacante ja acertou.
        boolean confere = MessageDigest.isEqual(
                esperada.getBytes(StandardCharsets.UTF_8),
                assinaturaRecebida.getBytes(StandardCharsets.UTF_8)
        );
        if (!confere) {
            throw new InvalidWebhookSignatureException("Assinatura do webhook invalida!");
        }
    }
}
