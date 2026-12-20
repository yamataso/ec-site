package com.example.ec_site.cart;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    // カートに商品を追加（すでに同じ商品があれば数量を加算、なければ新規登録）
    public void addToCart(Integer userId, Integer productId, Integer quantity) {
        if (userId == null || productId == null || quantity == null || quantity < 1) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        cartRepository.findByUserIdAndProductId(userId, productId).ifPresentOrElse(
            existingCart -> {
                existingCart.setQuantity(existingCart.getQuantity() + quantity);
                existingCart.setUpdatedAt(now);
                cartRepository.save(existingCart);
            },
            () -> {
                Cart newCart = new Cart();
                newCart.setUserId(userId);
                newCart.setProductId(productId);
                newCart.setQuantity(quantity);
                newCart.setCreatedAt(now);
                newCart.setUpdatedAt(now);
                cartRepository.save(newCart);
            }
        );
    }

    public List<Cart> findCartItemsByUserId(Integer userId) {
        return cartRepository.findByUserIdOrderByCartIdAsc(userId);
    }

    public void updateQuantity(Integer cartId, Integer userId, Integer quantity) {
        if (quantity == null || quantity < 1) {
            return;
        }
        cartRepository.findById(cartId).ifPresent(cart -> {
            if (cart.getUserId().equals(userId)) {
                cart.setQuantity(quantity);
                cart.setUpdatedAt(LocalDateTime.now());
                cartRepository.save(cart);
            }
        });
    }

    public void deleteCartItem(Integer cartId, Integer userId) {
        cartRepository.deleteByCartIdAndUserId(cartId, userId);
    }

    public int getTotalQuantity(List<Cart> cartList) {
        int total = 0;
        for (Cart item : cartList) {
            if (item.getQuantity() != null) {
                total += item.getQuantity();
            }
        }
        return total;
    }

    public int getTotalPrice(List<Cart> cartList) {
        int total = 0;
        for (Cart item : cartList) {
            total += item.getSubtotalPrice();
        }
        return total;
    }

    public int getTotalTaxPrice(List<Cart> cartList) {
        int total = 0;
        for (Cart item : cartList) {
            total += item.getSubtotalTaxPrice();
        }
        return total;
    }
}