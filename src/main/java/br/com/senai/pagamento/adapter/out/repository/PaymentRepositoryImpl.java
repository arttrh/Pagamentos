package br.com.senai.pagamento.adapter.out.repository;

import br.com.senai.pagamento.adapter.out.repository.entity.PaymentEntity;
import br.com.senai.pagamento.adapter.out.repository.mapper.PaymentEntityMapper;
import br.com.senai.pagamento.adapter.out.repository.persistence.PaymentJpaRepository;
import br.com.senai.pagamento.application.core.domain.model.PaymentDomain;
import br.com.senai.pagamento.application.port.out.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PaymentRepositoryImpl implements PaymentRepository {

    private final PaymentJpaRepository jpaRepository;
    private final PaymentEntityMapper entityMapper;

    @Override
    public PaymentDomain save(PaymentDomain domain) {
        PaymentEntity entity = entityMapper.toEntity(domain);
        PaymentEntity saved = jpaRepository.save(entity);
        return entityMapper.toDomain(saved);
    }

    @Override
    public Optional<PaymentDomain> findById(UUID paymentId) {
        return jpaRepository
                .findById(paymentId)
                .map(entityMapper::toDomain);
    }

    @Override
    public Optional<PaymentDomain> findByExternalPaymentId(String externalPaymentId) {
        return jpaRepository
                .findByExternalPaymentId(externalPaymentId)
                .map(entityMapper::toDomain);
    }
}
