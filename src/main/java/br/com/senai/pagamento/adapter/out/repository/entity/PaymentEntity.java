package br.com.senai.pagamento.adapter.out.repository.entity;

import br.com.senai.pagamento.application.core.domain.enums.PaymentGateway;
import br.com.senai.pagamento.application.core.domain.enums.PaymentMethod;
import br.com.senai.pagamento.application.core.domain.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity(name = "Payment")
@Table(name = "payments")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@EqualsAndHashCode(of = "paymentId")
public class PaymentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "payment_id")
    private UUID paymentId;

    @Column(
            name = "business_reference",
            nullable = false,
            unique = true
    )
    private String businessReference;

    @Column(name = "source_system", nullable = false)
    private String sourceSystem;

    @Column(name = "service_name", nullable = false)
    private String serviceName;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private PaymentGateway gateway;

    @Enumerated(EnumType.STRING)
    private PaymentMethod method;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "customer_email")
    private String customerEmail;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(name = "external_payment_id", unique = true)
    private String externalPaymentId;

    @Lob
    @Column(name = "qr_code")
    private String qrCode;

    @Column(name = "pix_code")
    private String pixCode;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}