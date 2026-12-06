
package com.shopsphere.cart;

import com.shopsphere.cart.dto.AddToCartRequest;
import com.shopsphere.cart.dto.CartResponse;
import com.shopsphere.cart.dto.UpdateCartItemRequest;
import com.shopsphere.common.exception.ResourceNotFoundException;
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
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // Get user's cart
    public CartResponse getCart(String email) {

        Cart cart = getOrCreateCart(email);

        return mapToResponse(cart);
    }

    // Add product to cart
    public CartResponse addToCart(
            String email,
            AddToCartRequest request) {

        Cart cart = getOrCreateCart(email);

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + request.getProductId()));

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId()
                        .equals(product.getId()))
                .findFirst()
                .orElse(null);

        int newQuantity = request.getQuantity();

        if (existingItem != null) {
            newQuantity += existingItem.getQuantity();
        }

        validateStock(product, newQuantity);

        if (existingItem != null) {

            existingItem.setQuantity(newQuantity);
            cartItemRepository.save(existingItem);

        } else {

            CartItem cartItem = new CartItem();

            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(newQuantity);

            cart.getItems().add(cartItem);
        }

        return mapToResponse(cart);
    }

    // Update cart item quantity
    public CartResponse updateCartItem(
            String email,
            Long productId,
            UpdateCartItemRequest request) {

        Cart cart = getOrCreateCart(email);

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found in cart"));

        validateStock(cartItem.getProduct(), request.getQuantity());

        cartItem.setQuantity(request.getQuantity());

        cartItemRepository.save(cartItem);

        return mapToResponse(cart);
    }

    // Remove product from cart
    public CartResponse removeFromCart(
            String email,
            Long productId) {

        Cart cart = getOrCreateCart(email);

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found in cart"));

        cart.getItems().remove(cartItem);

        return mapToResponse(cart);
    }

    // Get existing cart or create a new one
    private Cart getOrCreateCart(String email) {

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(user);
                    return cartRepository.save(cart);
                });
    }

    // Validate available product stock
    private void validateStock(Product product, int quantity) {

        if (quantity > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                    "Insufficient stock for product: " + product.getName());
        }
    }

    // Convert Cart Entity into CartResponse DTO
    private CartResponse mapToResponse(Cart cart) {

        List<CartResponse.CartItemResponse> items =
                cart.getItems().stream()
                        .map(item -> {

                            BigDecimal price = item.getProduct().getPrice();

                            BigDecimal subtotal = price.multiply(
                                    BigDecimal.valueOf(item.getQuantity()));

                            return new CartResponse.CartItemResponse(
                                    item.getProduct().getId(),
                                    item.getProduct().getName(),
                                    price,
                                    item.getQuantity(),
                                    subtotal
                            );
                        })
                        .toList();

        BigDecimal totalAmount = items.stream()
                .map(CartResponse.CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(
                cart.getId(),
                items,
                totalAmount,
                cart.getCreatedAt(),
                cart.getUpdatedAt()
        );
    }

    // Clear all items from user's cart
    public CartResponse clearCart(String email) {

        Cart cart = getOrCreateCart(email);

        cart.getItems().clear();

        return mapToResponse(cart);
    }

}
