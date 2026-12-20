package com.example.ec_site.cart;

import java.time.LocalDateTime;

import com.example.ec_site.product.Product;
import com.example.ec_site.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "carts")
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cart_id")
    private Integer cartId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "product_id", nullable = false)
    private Integer productId;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 遅延読み込みによる no session を防ぐため EAGER に変更
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    // 税抜小計（価格 × 数量）
    public int getSubtotalPrice() {
        int unitPrice = (product != null && product.getPrice() != null) ? product.getPrice() : 0;
        int qty = (quantity != null) ? quantity : 0;
        return unitPrice * qty;
    }

    // 税込単価（products.tax_price があればそれを優先し、なければ価格の10%加算で算出）
    public int getUnitTaxPrice() {
        if (product == null) {
            return 0;
        }
        if (product.getTaxPrice() != null) {
            return product.getTaxPrice();
        }
        int basePrice = (product.getPrice() != null) ? product.getPrice() : 0;
        return (int) Math.floor(basePrice * 1.1);
    }

    // 消費税込小計（税込単価 × 数量）
    public int getSubtotalTaxPrice() {
        int qty = (quantity != null) ? quantity : 0;
        return getUnitTaxPrice() * qty;
    }

    public Integer getCartId() { return cartId; }
    public void setCartId(Integer cartId) { this.cartId = cartId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}