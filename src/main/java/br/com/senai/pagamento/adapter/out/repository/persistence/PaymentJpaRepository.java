package br.com.senai.pagamento.adapter.out.repository.persistence;

import br.com.senai.pagamento.adapter.out.repository.entity.PaymentEntity;
import br.com.senai.pagamento.application.core.domain.model.PaymentDomain;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentJpaRepository extends JpaRepository<PaymentEntity, UUID> {
    Optional<PaymentEntity> findByExternalPaymentId(String externalPaymentId);
}