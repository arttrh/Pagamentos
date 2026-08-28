package br.com.senai.pagamento.application.port.in;

import br.com.senai.pagamento.adapter.in.controller.request.CreatePaymentRequest;
import br.com.senai.pagamento.adapter.in.controller.request.RefundPaymentRequest;
import br.com.senai.pagamento.adapter.in.controller.response.PaymentDetailResponse;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

public interface StdPayment {

    ResponseEntity<PaymentDetailResponse> toPay(CreatePaymentRequest data);

    ResponseEntity<PaymentDetailResponse> findById(UUID paymentId);

    ResponseEntity<Void> toRefund(RefundPaymentRequest data);
}
