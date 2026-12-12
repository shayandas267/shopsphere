
package com.shopsphere.order;

import com.shopsphere.cart.Cart;
import com.shopsphere.cart.CartItem;
import com.shopsphere.cart.CartRepository;
import com.shopsphere.cart.CartService;
import com.shopsphere.common.exception.ResourceNotFoundException;
import com.shopsphere.order.dto.OrderItemResponse;
import com.shopsphere.order.dto.OrderResponse;
import com.shopsphere.product.Product;
import com.shopsphere.product.ProductRepository;
import com.shopsphere.user.User;
import com.shopsphere.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class OrderService {

        private final OrderRepository orderRepository;
        private final CartRepository cartRepository;
        private final UserRepository userRepository;
        private final ProductRepository productRepository;
        private final CartService cartService;

        public OrderService(
                        OrderRepository orderRepository,
                        CartRepository cartRepository,
                        UserRepository userRepository,
                        ProductRepository productRepository,
                        CartService cartService) {
                this.orderRepository = orderRepository;
                this.cartRepository = cartRepository;
                this.userRepository = userRepository;
                this.productRepository = productRepository;
                this.cartService = cartService;
        }

        // Place order using current user's cart
        public OrderResponse placeOrder(String email) {

                User user = userRepository.findByEmailIgnoreCase(email)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                Cart cart = cartRepository.findByUserId(user.getId())
                                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

                if (cart.getItems().isEmpty()) {
                        throw new IllegalArgumentException("Cannot place order with an empty cart");
                }

                Order order = new Order();
                order.setUser(user);

                BigDecimal totalAmount = BigDecimal.ZERO;

                for (CartItem cartItem : cart.getItems()) {

                        Product product = cartItem.getProduct();
                        int quantity = cartItem.getQuantity();

                        if (product.getStockQuantity() < quantity) {
                                throw new IllegalArgumentException(
                                                "Insufficient stock for product: " + product.getName());
                        }

                        BigDecimal price = product.getPrice();
                        BigDecimal subtotal = price.multiply(BigDecimal.valueOf(quantity));

                        OrderItem orderItem = new OrderItem();
                        orderItem.setOrder(order);
                        orderItem.setProduct(product);
                        orderItem.setProductName(product.getName());
                        orderItem.setPrice(price);
                        orderItem.setQuantity(quantity);
                        orderItem.setSubtotal(subtotal);

                        order.getItems().add(orderItem);

                        product.setStockQuantity(product.getStockQuantity() - quantity);
                        productRepository.save(product);

                        totalAmount = totalAmount.add(subtotal);
                }

                order.setTotalAmount(totalAmount);

                Order savedOrder = orderRepository.save(order);

                cartService.clearCart(email);

                return mapToResponse(savedOrder);
        }

        // Retrieve all orders of current user
        @Transactional(readOnly = true)
        public List<OrderResponse> getMyOrders(String email) {

                User user = userRepository.findByEmailIgnoreCase(email)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                return orderRepository
                                .findByUserIdOrderByCreatedAtDesc(user.getId())
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // Cancel an existing order
        public OrderResponse cancelOrder(String email, Long orderId) {

                User user = userRepository.findByEmailIgnoreCase(email)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                Order order = orderRepository
                                .findByIdAndUserId(orderId, user.getId())
                                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

                if (order.getStatus() != OrderStatus.PENDING
                                && order.getStatus() != OrderStatus.CONFIRMED) {
                        throw new IllegalArgumentException(
                                        "This order cannot be cancelled");
                }

                for (OrderItem item : order.getItems()) {

                        Product product = item.getProduct();

                        product.setStockQuantity(
                                        product.getStockQuantity() + item.getQuantity());

                        productRepository.save(product);
                }

                order.setStatus(OrderStatus.CANCELLED);

                return mapToResponse(order);
        }

        // Retrieve a specific order of current user
        @Transactional(readOnly = true)
        public OrderResponse getMyOrder(String email, Long orderId) {

                User user = userRepository.findByEmailIgnoreCase(email)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                Order order = orderRepository
                                .findByIdAndUserId(orderId, user.getId())
                                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

                return mapToResponse(order);
        }

        private OrderResponse mapToResponse(Order order) {

                List<OrderItemResponse> items = order.getItems()
                                .stream()
                                .map(item -> new OrderItemResponse(
                                                item.getProduct().getId(),
                                                item.getProductName(),
                                                item.getPrice(),
                                                item.getQuantity(),
                                                item.getSubtotal()))
                                .toList();

                return new OrderResponse(
                                order.getId(),
                                order.getStatus(),
                                items,
                                order.getTotalAmount(),
                                order.getCreatedAt(),
                                order.getUpdatedAt());
        }

        // Admin: Retrieve all customers' orders
        @Transactional(readOnly = true)
        public List<OrderResponse> getAllOrders() {

                return orderRepository
                                .findAllByOrderByCreatedAtDesc()
                                .stream()
                                .map(this::mapToResponse)
                                .toList();
        }

        // Admin: Update order status
        public OrderResponse updateOrderStatus(
                        Long orderId, OrderStatus newStatus) {

                Order order = orderRepository.findById(orderId)
                                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

                if (order.getStatus() == OrderStatus.CANCELLED
                                || order.getStatus() == OrderStatus.DELIVERED) {
                        throw new IllegalArgumentException(
                                        "Cannot update a cancelled or delivered order");
                }

                boolean validTransition = (order.getStatus() == OrderStatus.PENDING
                                && newStatus == OrderStatus.CONFIRMED)
                                || (order.getStatus() == OrderStatus.CONFIRMED
                                                && newStatus == OrderStatus.SHIPPED)
                                || (order.getStatus() == OrderStatus.SHIPPED
                                                && newStatus == OrderStatus.DELIVERED);

                if (!validTransition) {
                        throw new IllegalArgumentException(
                                        "Invalid order status transition");
                }

                order.setStatus(newStatus);

                return mapToResponse(order);
        }

}
