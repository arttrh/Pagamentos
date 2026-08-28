package br.com.senai.pagamento.application.service;

import br.com.senai.pagamento.application.core.domain.enums.PaymentGateway;
import br.com.senai.pagamento.application.port.out.StdGateway;
import br.com.senai.pagamento.exception.type.GatewayNotSupportedException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Escolhe a implementacao de gateway pedida no pagamento.
 *
 * Antes o servico recebia um unico StdGateway injetado, entao o campo "gateway"
 * da requisicao era ignorado e getGateway() nunca era usado.
 */
@Component
public class GatewayResolver {

    private final Map<PaymentGateway, StdGateway> gateways;

    public GatewayResolver(List<StdGateway> implementacoes) {
        this.gateways = implementacoes.stream().collect(
                java.util.stream.Collectors.toMap(
                        StdGateway::getGateway,
                        Function.identity()
                )
        );
    }

    public StdGateway resolver(PaymentGateway gateway) {
        if (gateway == null) {
            throw new GatewayNotSupportedException("Gateway nao informado!");
        }
        StdGateway encontrado = gateways.get(gateway);
        if (encontrado == null) {
            throw new GatewayNotSupportedException(
                    "Gateway " + gateway + " ainda nao tem implementacao! Disponiveis: "
                            + gateways.keySet()
            );
        }
        return encontrado;
    }
}
