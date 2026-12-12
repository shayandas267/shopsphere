
package com.shopsphere.payment;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import com.shopsphere.cart.CartService;
import com.shopsphere.order.OrderRepository;
import com.shopsphere.order.OrderStatus;
import com.shopsphere.payment.dto.CreatePaymentResponse;
import com.shopsphere.payment.dto.RecordPaymentFailureRequest;
import com.shopsphere.payment.dto.VerifyPaymentRequest;
import com.shopsphere.payment.dto.VerifyPaymentResponse;
import com.shopsphere.product.Product;
import com.shopsphere.product.ProductRepository;
import com.shopsphere.user.User;
import com.shopsphere.user.UserRepository;
import jakarta.transaction.Transactional;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PaymentService {

        private final RazorpayClient razorpayClient;
        private final PaymentRepository paymentRepository;
        private final OrderRepository orderRepository;
        private final UserRepository userRepository;
        private final CartService cartService;
        private final ProductRepository productRepository;

        @Value("${razorpay.key-id}")
        private String razorpayKeyId;

        @Value("${razorpay.key-secret}")
        private String razorpayKeySecret;

        public PaymentService(
                        RazorpayClient razorpayClient,
                        PaymentRepository paymentRepository,
                        OrderRepository orderRepository,
                        UserRepository userRepository,
                        CartService cartService,
                        ProductRepository productRepository) {

                this.razorpayClient = razorpayClient;
                this.paymentRepository = paymentRepository;
                this.orderRepository = orderRepository;
                this.userRepository = userRepository;
                this.cartService = cartService;
                this.productRepository = productRepository;
        }

        @Transactional
        public CreatePaymentResponse createPayment(String email, Long orderId) {

                User user = userRepository.findByEmailIgnoreCase(email)
                                .orElseThrow(() -> new IllegalArgumentException("User not found."));

                com.shopsphere.order.Order shopOrder = orderRepository.findByIdAndUserId(orderId, user.getId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Order not found with ID: " + orderId));

                if (shopOrder.getStatus() != OrderStatus.PENDING) {
                        throw new IllegalArgumentException(
                                        "Payment can only be created for pending orders.");
                }

                if (paymentRepository.findByOrderId(orderId).stream()
                                .anyMatch(payment -> payment.getStatus() == PaymentStatus.SUCCESS)) {
                        throw new IllegalArgumentException(
                                        "This order has already been paid.");
                }

                try {
                        long amountInPaise = shopOrder.getTotalAmount()
                                        .multiply(BigDecimal.valueOf(100))
                                        .setScale(0, RoundingMode.HALF_UP)
                                        .longValueExact();

                        JSONObject orderRequest = new JSONObject();
                        orderRequest.put("amount", amountInPaise);
                        orderRequest.put("currency", "INR");
                        orderRequest.put("receipt", "order_" + orderId);

                        com.razorpay.Order razorpayOrder = razorpayClient.orders.create(orderRequest);

                        Payment payment = new Payment();
                        payment.setOrder(shopOrder);
                        payment.setRazorpayOrderId(razorpayOrder.get("id"));
                        payment.setAmount(shopOrder.getTotalAmount());
                        payment.setStatus(PaymentStatus.CREATED);

                        paymentRepository.save(payment);

                        return new CreatePaymentResponse(
                                        payment.getId(),
                                        payment.getRazorpayOrderId(),
                                        payment.getAmount(),
                                        "INR",
                                        razorpayKeyId);

                } catch (RazorpayException e) {
                        throw new IllegalStateException(
                                        "Unable to create Razorpay payment order.", e);
                }
        }

        @Transactional
        public VerifyPaymentResponse verifyPayment(
                        String email,
                        VerifyPaymentRequest request) {

                User user = userRepository.findByEmailIgnoreCase(email)
                                .orElseThrow(() -> new IllegalArgumentException("User not found."));

                Payment payment = paymentRepository
                                .findByRazorpayOrderId(request.getRazorpayOrderId())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Payment order not found."));

                com.shopsphere.order.Order shopOrder = payment.getOrder();

                if (!shopOrder.getUser().getId().equals(user.getId())) {
                        throw new IllegalArgumentException(
                                        "You are not authorized to verify this payment.");
                }

                if (payment.getStatus() == PaymentStatus.SUCCESS) {
                        throw new IllegalArgumentException(
                                        "This payment has already been verified.");
                }

                if (shopOrder.getStatus() != OrderStatus.PENDING) {
                        throw new IllegalArgumentException(
                                        "This order cannot be paid in its current status.");
                }

                try {
                        // 1. Verify Razorpay payment signature.
                        JSONObject attributes = new JSONObject();
                        attributes.put(
                                        "razorpay_order_id",
                                        request.getRazorpayOrderId());
                        attributes.put(
                                        "razorpay_payment_id",
                                        request.getRazorpayPaymentId());
                        attributes.put(
                                        "razorpay_signature",
                                        request.getRazorpaySignature());

                        boolean isValid = Utils.verifyPaymentSignature(
                                        attributes,
                                        razorpayKeySecret);

                        if (!isValid) {
                                throw new IllegalArgumentException(
                                                "Invalid payment signature.");
                        }

                        // 2. Fetch actual payment details from Razorpay.
                        com.razorpay.Payment razorpayPayment = razorpayClient.payments.fetch(
                                        request.getRazorpayPaymentId());

                        // 3. Verify payment ID and Razorpay Order ID.
                        String actualPaymentId = razorpayPayment.get("id");

                        String actualOrderId = razorpayPayment.get("order_id");

                        if (!request.getRazorpayPaymentId()
                                        .equals(actualPaymentId)) {
                                throw new IllegalArgumentException(
                                                "Payment ID mismatch.");
                        }

                        if (!payment.getRazorpayOrderId()
                                        .equals(actualOrderId)) {
                                throw new IllegalArgumentException(
                                                "Razorpay Order ID mismatch.");
                        }

                        // 4. Verify actual payment status.
                        String razorpayStatus = razorpayPayment.get("status");

                        if (!"captured".equalsIgnoreCase(razorpayStatus)) {
                                throw new IllegalArgumentException(
                                                "Payment is not captured yet. Current status: "
                                                                + razorpayStatus);
                        }

                        // 5. Verify actual payment amount.
                        Number actualAmount = (Number) razorpayPayment.get("amount");

                        long expectedAmount = shopOrder.getTotalAmount()
                                        .multiply(BigDecimal.valueOf(100))
                                        .setScale(0, RoundingMode.HALF_UP)
                                        .longValueExact();

                        if (actualAmount.longValue() != expectedAmount) {
                                throw new IllegalArgumentException(
                                                "Payment amount does not match the order amount.");
                        }

                        // 6. Verify currency.
                        String currency = razorpayPayment.get("currency");

                        if (!"INR".equalsIgnoreCase(currency)) {
                                throw new IllegalArgumentException(
                                                "Invalid payment currency.");
                        }

                        // 7. Validate all product stock before deducting anything.
                        for (var item : shopOrder.getItems()) {
                                Product product = item.getProduct();

                                if (product.getStockQuantity() < item.getQuantity()) {
                                        throw new IllegalArgumentException(
                                                        "Insufficient stock for product: "
                                                                        + product.getName()
                                                                        + ". Payment requires refund handling.");
                                }
                        }

                        // 8. Deduct stock only after all payment checks pass.
                        for (var item : shopOrder.getItems()) {
                                Product product = item.getProduct();

                                product.setStockQuantity(
                                                product.getStockQuantity() - item.getQuantity());

                                productRepository.save(product);
                        }

                        // 9. Update ShopSphere payment and order.
                        payment.setRazorpayPaymentId(actualPaymentId);
                        payment.setPaymentMethod(
                                        razorpayPayment.get("method"));
                        payment.setStatus(PaymentStatus.SUCCESS);

                        shopOrder.setStatus(OrderStatus.CONFIRMED);

                        paymentRepository.save(payment);
                        orderRepository.save(shopOrder);

                        // 10. Clear cart after successful payment.
                        cartService.clearCart(email);

                        return new VerifyPaymentResponse(
                                        payment.getId(),
                                        payment.getRazorpayPaymentId(),
                                        payment.getStatus(),
                                        shopOrder.getId(),
                                        shopOrder.getStatus(),
                                        "Payment verified successfully.");

                } catch (RazorpayException e) {
                        throw new IllegalStateException(
                                        "Unable to fetch payment details from Razorpay.", e);
                }
        }

        @Transactional
        public void recordPaymentFailure(
                        String email,
                        RecordPaymentFailureRequest request) {

                User user = userRepository.findByEmailIgnoreCase(email)
                                .orElseThrow(() -> new IllegalArgumentException("User not found."));

                Payment payment = paymentRepository
                                .findByRazorpayOrderId(request.getRazorpayOrderId())
                                .orElseThrow(() -> new IllegalArgumentException("Payment order not found."));

                com.shopsphere.order.Order shopOrder = payment.getOrder();

                if (!shopOrder.getUser().getId().equals(user.getId())) {
                        throw new IllegalArgumentException(
                                        "You are not authorized to update this payment.");
                }

                if (payment.getStatus() == PaymentStatus.SUCCESS) {
                        throw new IllegalArgumentException(
                                        "Successful payment cannot be marked as failed.");
                }

                if (shopOrder.getStatus() != OrderStatus.PENDING) {
                        throw new IllegalArgumentException(
                                        "This order cannot be updated.");
                }

                try {
                        com.razorpay.Payment razorpayPayment = razorpayClient.payments.fetch(
                                        request.getRazorpayPaymentId());

                        String actualOrderId = razorpayPayment.get("order_id");
                        String actualPaymentId = razorpayPayment.get("id");
                        String actualStatus = razorpayPayment.get("status");

                        if (!request.getRazorpayPaymentId().equals(actualPaymentId)
                                        || !payment.getRazorpayOrderId().equals(actualOrderId)) {
                                throw new IllegalArgumentException(
                                                "Payment details do not match.");
                        }

                        if (!"failed".equalsIgnoreCase(actualStatus)) {
                                throw new IllegalArgumentException(
                                                "Razorpay has not confirmed this payment as failed.");
                        }

                        payment.setRazorpayPaymentId(actualPaymentId);
                        payment.setStatus(PaymentStatus.FAILED);
                        payment.setFailureReason(
                                        razorpayPayment.get("error_description"));

                        paymentRepository.save(payment);

                } catch (RazorpayException e) {
                        throw new IllegalStateException(
                                        "Unable to fetch payment details from Razorpay.", e);
                }
        }

}
