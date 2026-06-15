package br.com.senai.pagamento.adapter.out.repository.mapper;

import br.com.senai.pagamento.adapter.out.repository.entity.PaymentEntity;
import br.com.senai.pagamento.application.core.domain.model.PaymentDomain;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class PaymentEntityMapper {
    public PaymentDomain toDomain(PaymentEntity entity) {
        if (entity.getStatus() == null) {
            throw new IllegalArgumentException(
                    "Status da entidade não pode ser nulo!"
            );
        }
        if (entity.getGateway() == null) {
            throw new IllegalArgumentException(
                    "Gateway da entidade não pode ser nulo!"
            );
        }
        return new PaymentDomain(
                entity.getPaymentId(),
                entity.getBusinessReference(),
                entity.getSourceSystem(),
                entity.getServiceName(),
                entity.getAmount(),
                entity.getGateway(),
                entity.getMethod(),
                entity.getCustomerName(),
                entity.getCustomerEmail(),
                entity.getCreatedAt() != null ? entity.getCreatedAt() : LocalDateTime.now(),
                entity.getStatus(),
                entity.getExternalPaymentId(),
                entity.getQrCode(),
                entity.getPixCode(),
                entity.getUpdatedAt()
        );
    }

    public PaymentEntity toEntity(PaymentDomain domain) {
        return new PaymentEntity(
                domain.getPaymentId(),
                domain.getBusinessReference(),
                domain.getSourceSystem(),
                domain.getServiceName(),
                domain.getAmount(),
                domain.getGateway(),
                domain.getMethod(),
                domain.getCustomerName(),
                domain.getCustomerEmail(),
                domain.getCreatedAt(),
                domain.getStatus(),
                domain.getExternalPaymentId(),
                domain.getQrCode(),
                domain.getPixCode(),
                domain.getUpdatedAt()
        );
    }
}