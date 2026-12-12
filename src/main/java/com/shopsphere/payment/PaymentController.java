
package com.shopsphere.payment;

import com.shopsphere.payment.dto.CreatePaymentResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.shopsphere.payment.dto.VerifyPaymentRequest;
import com.shopsphere.payment.dto.VerifyPaymentResponse;
import com.shopsphere.payment.dto.RecordPaymentFailureRequest;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/orders/{orderId}")
    @ResponseStatus(HttpStatus.CREATED)
    public CreatePaymentResponse createPayment(
            Authentication authentication,
            @PathVariable Long orderId) {

        return paymentService.createPayment(
                authentication.getName(),
                orderId);
    }

    @PostMapping("/verify")
    public VerifyPaymentResponse verifyPayment(
            Authentication authentication,
            @jakarta.validation.Valid @RequestBody VerifyPaymentRequest request) {

        return paymentService.verifyPayment(
                authentication.getName(),
                request);
    }

    @PostMapping("/failure")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recordPaymentFailure(
            Authentication authentication,
            @jakarta.validation.Valid @RequestBody RecordPaymentFailureRequest request) {

        paymentService.recordPaymentFailure(
                authentication.getName(),
                request);
    }
}
