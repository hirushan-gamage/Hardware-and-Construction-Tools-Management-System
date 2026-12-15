package com.hardwaremanagement.service;

import com.hardwaremanagement.dto.CartItem;
import com.hardwaremanagement.model.Product;
import com.hardwaremanagement.util.ProductNotFoundException;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
public class CartService {

    private static final Logger log = LoggerFactory.getLogger(CartService.class);

    private static final String CART_SESSION_KEY = "CART";

    private final ProductService productService;

    public CartService(ProductService productService) {
        this.productService = productService;
    }

    @SuppressWarnings("unchecked")
    public Map<Long, CartItem> getCart(HttpSession session) {
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    public void addItem(HttpSession session, Long productId, int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        Product product = productService.findById(productId);
        if (product == null) {
            throw new ProductNotFoundException("Product not found: " + productId);
        }

        Map<Long, CartItem> cart = getCart(session);
        CartItem existing = cart.get(productId);

        if (existing != null) {
            existing.setQuantity(Math.max(1, existing.getQuantity() + qty));
            existing.recalculate();
        } else {
            CartItem item = CartItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .unitPrice(product.getSellingPrice())
                    .quantity(qty)
                    .build();
            item.recalculate();
            cart.put(productId, item);
        }

        session.setAttribute(CART_SESSION_KEY, cart);
        log.info("Added {} x {} to cart", qty, product.getName());
    }

    public void removeItem(HttpSession session, Long productId) {
        Map<Long, CartItem> cart = getCart(session);
        cart.remove(productId);
        session.setAttribute(CART_SESSION_KEY, cart);
        log.info("Removed product {} from cart", productId);
    }

    public void updateItem(HttpSession session, Long productId, int qty) {
        Map<Long, CartItem> cart = getCart(session);
        CartItem item = cart.get(productId);
        if (item != null) {
            if (qty <= 0) {
                cart.remove(productId);
            } else {
                item.setQuantity(qty);
                item.recalculate();
            }
            session.setAttribute(CART_SESSION_KEY, cart);
        }
    }

    public BigDecimal getCartTotal(HttpSession session) {
        Map<Long, CartItem> cart = getCart(session);
        return cart.values().stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getCartItemCount(HttpSession session) {
        Map<Long, CartItem> cart = getCart(session);
        return cart.values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    public void clearCart(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
        log.info("Cart cleared");
    }
}
