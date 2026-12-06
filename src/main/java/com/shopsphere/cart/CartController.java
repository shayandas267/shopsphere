
package com.shopsphere.cart;

import com.shopsphere.cart.dto.AddToCartRequest;
import com.shopsphere.cart.dto.CartResponse;
import com.shopsphere.cart.dto.UpdateCartItemRequest;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Get current user's cart
    @GetMapping
    public ResponseEntity<CartResponse> getCart(
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(cartService.getCart(email));
    }

    // Add product to cart
    @PostMapping("/items")
    public ResponseEntity<CartResponse> addToCart(
            Authentication authentication,
            @Valid @RequestBody AddToCartRequest request) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                cartService.addToCart(email, request));
    }

    // Update cart item quantity
    @PutMapping("/items/{productId}")
    public ResponseEntity<CartResponse> updateCartItem(
            Authentication authentication,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateCartItemRequest request) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                cartService.updateCartItem(email, productId, request));
    }

    // Remove product from cart
    @DeleteMapping("/items/{productId}")
    public ResponseEntity<CartResponse> removeFromCart(
            Authentication authentication,
            @PathVariable Long productId) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                cartService.removeFromCart(email, productId));
    }


    // Clear current user's cart
    @DeleteMapping
    public ResponseEntity<CartResponse> clearCart(
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(cartService.clearCart(email));
    }

}
