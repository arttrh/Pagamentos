package br.com.senai.pagamento.adapter.out.gateway.fakepayment;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.time.Duration;

/**
 * Configuracao da emulacao (prefixo pagamento.gateway.fake no application.properties).
 */
@ConfigurationProperties(prefix = "pagamento.gateway.fake")
public record FakeGatewayProperties(
        boolean callbackEnabled,
        String callbackUrl,
        Duration callbackDelay,
        BigDecimal valorRecusa) {

    public FakeGatewayProperties {
        if (callbackDelay == null) {
            callbackDelay = Duration.ofSeconds(2);
        }
    }
}
