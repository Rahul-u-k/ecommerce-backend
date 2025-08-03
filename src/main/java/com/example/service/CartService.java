package com.example.service;

import com.example.dto.CartItemDTO;
import com.example.exception.ResourceNotFoundException;
import com.example.model.*;
import com.example.repo.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepo;
    private final UserRepository userRepo;
    private final ProductRepository productRepo;
    private final CartItemRepository cartItemRepo;

    public CartService(CartRepository cartRepo, UserRepository userRepo, ProductRepository productRepo, CartItemRepository cartItemRepo) {
        this.cartRepo = cartRepo;
        this.userRepo = userRepo;
        this.productRepo = productRepo;
        this.cartItemRepo = cartItemRepo;
    }

    public CartItem addToCart(Long userId, CartItemDTO dto) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Product product = productRepo.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + dto.getProductId()));

        Cart cart = cartRepo.findByUser(user).orElseGet(() -> {
            Cart newCart = Cart.builder().user(user).build();
            return cartRepo.save(newCart);
        });

        CartItem cartItem = cartItemRepo.findByCartAndProduct(cart, product)
                .orElse(CartItem.builder().
                		 cart(cart)
                		.product(product)
                		.quantity(0)
                		.build());

        cartItem.setQuantity(cartItem.getQuantity() + dto.getQuantity());
        return cartItemRepo.save(cartItem);
    }

    public List<CartItem> getCartItems(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Cart cart = cartRepo.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user id: " + userId));

        return cartItemRepo.findByCart(cart);
    }

    public void removeItemFromCart(Long userId, Long itemId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        CartItem item = cartItemRepo.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId));

        if (!item.getCart().getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to remove item");
        }

        cartItemRepo.delete(item);
    }

    public void clearCart(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Cart cart = cartRepo.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user id: " + userId));

        List<CartItem> items = cartItemRepo.findByCart(cart);
        cartItemRepo.deleteAll(items);
    }
}
