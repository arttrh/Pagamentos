package br.com.senai.pagamento.adapter.in.controller;

import br.com.senai.pagamento.adapter.in.controller.request.CreatePaymentRequest;
import br.com.senai.pagamento.adapter.in.controller.request.RefundPaymentRequest;
import br.com.senai.pagamento.adapter.in.controller.response.PaymentDetailResponse;
import br.com.senai.pagamento.application.port.in.StdPayment;
import br.com.senai.pagamento.application.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/pagamento/payments")
@RequiredArgsConstructor
public class PaymentController implements StdPayment {

    private final PaymentService service;

    @Override
    @PostMapping
    public ResponseEntity<PaymentDetailResponse> toPay(
            @RequestBody @Valid CreatePaymentRequest data) {
        return ResponseEntity.ok(service.createPayment(data));
    }

    /** Consulta o pagamento -- util para acompanhar a mudanca de status pelo webhook. */
    @Override
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentDetailResponse> findById(@PathVariable UUID paymentId) {
        return ResponseEntity.ok(service.findById(paymentId));
    }

    @Override
    @PostMapping("/refund")
    public ResponseEntity<Void> toRefund(
            @RequestBody @Valid RefundPaymentRequest data) {
        service.refundPayment(data);
        return ResponseEntity.accepted().build();
    }
}
