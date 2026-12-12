
package com.shopsphere.payment.dto;

import com.shopsphere.payment.PaymentStatus;
import com.shopsphere.order.OrderStatus;

public class VerifyPaymentResponse {

    private Long paymentId;
    private String razorpayPaymentId;
    private PaymentStatus paymentStatus;
    private Long orderId;
    private OrderStatus orderStatus;
    private String message;

    public VerifyPaymentResponse(
            Long paymentId,
            String razorpayPaymentId,
            PaymentStatus paymentStatus,
            Long orderId,
            OrderStatus orderStatus,
            String message) {
        this.paymentId = paymentId;
        this.razorpayPaymentId = razorpayPaymentId;
        this.paymentStatus = paymentStatus;
        this.orderId = orderId;
        this.orderStatus = orderStatus;
        this.message = message;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public String getRazorpayPaymentId() {
        return razorpayPaymentId;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public Long getOrderId() {
        return orderId;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public String getMessage() {
        return message;
    }
}
