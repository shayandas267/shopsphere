
package com.shopsphere.payment.dto;

import java.math.BigDecimal;

public class CreatePaymentResponse {

    private Long paymentId;
    private String razorpayOrderId;
    private BigDecimal amount;
    private String currency;
    private String razorpayKeyId;

    public CreatePaymentResponse() {
    }

    public CreatePaymentResponse(
            Long paymentId,
            String razorpayOrderId,
            BigDecimal amount,
            String currency,
            String razorpayKeyId
    ) {
        this.paymentId = paymentId;
        this.razorpayOrderId = razorpayOrderId;
        this.amount = amount;
        this.currency = currency;
        this.razorpayKeyId = razorpayKeyId;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getRazorpayKeyId() {
        return razorpayKeyId;
    }
}
