package com.example.ec_site.order;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ec_site.cart.Cart;
import com.example.ec_site.cart.CartRepository;
import com.example.ec_site.product.Product;
import com.example.ec_site.product.ProductRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartRepository cartRepository;

    public static class OrderResult {
        private final Order order;
        private final List<OrderItemSummary> items;

        public OrderResult(Order order, List<OrderItemSummary> items) {
            this.order = order;
            this.items = items;
        }

        public Order getOrder() { return order; }
        public List<OrderItemSummary> getItems() { return items; }
    }

    public static class OrderItemSummary {
        private final Product product;
        private final int quantity;
        private final int unitTaxPrice;

        public OrderItemSummary(Product product, int quantity, int unitTaxPrice) {
            this.product = product;
            this.quantity = quantity;
            this.unitTaxPrice = unitTaxPrice;
        }

        public Product getProduct() { return product; }
        public int getQuantity() { return quantity; }
        public int getUnitTaxPrice() { return unitTaxPrice; }
        public int getSubtotalTaxPrice() { return unitTaxPrice * quantity; }
    }

    private int calcUnitTaxPrice(Product product) {
        if (product.getTaxPrice() != null) {
            return product.getTaxPrice();
        }
        int basePrice = (product.getPrice() != null) ? product.getPrice() : 0;
        return (int) Math.floor(basePrice * 1.1);
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderResult placeOrder(Integer userId, PurchaseForm form) {
        LocalDateTime now = LocalDateTime.now();
        List<OrderItemSummary> summaries = new ArrayList<>();
        int totalAmount = 0;

        boolean isSinglePurchase = form.getProductId() != null;
        List<Cart> cartItems = new ArrayList<>();

        if (isSinglePurchase) {
            Product product = productRepository.findById(form.getProductId())
                    .orElseThrow(() -> new IllegalStateException("対象の商品が見つかりません。"));
            int qty = (form.getQuantity() != null && form.getQuantity() > 0) ? form.getQuantity() : 1;
            checkAndDecreaseStock(product, qty, now);

            int unitTaxPrice = calcUnitTaxPrice(product);
            totalAmount = unitTaxPrice * qty;
            summaries.add(new OrderItemSummary(product, qty, unitTaxPrice));
        } else {
            cartItems = cartRepository.findByUserIdOrderByCartIdAsc(userId);
            if (cartItems.isEmpty()) {
                throw new IllegalStateException("カートに商品がありません。");
            }
            for (Cart cart : cartItems) {
                Product product = productRepository.findById(cart.getProductId())
                        .orElseThrow(() -> new IllegalStateException("カート内の商品が見つかりません。"));
                int qty = (cart.getQuantity() != null) ? cart.getQuantity() : 0;
                checkAndDecreaseStock(product, qty, now);

                int unitTaxPrice = calcUnitTaxPrice(product);
                totalAmount += unitTaxPrice * qty;
                summaries.add(new OrderItemSummary(product, qty, unitTaxPrice));
            }
        }

        // 1. orders 保存
        Order order = new Order();
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setStatus("ORDERED");
        order.setCreatedAt(now);
        order.setUpdatedAt(now);
        Order savedOrder = orderRepository.save(order);

        // 2. order_items 保存
        for (OrderItemSummary summary : summaries) {
            OrderItem item = new OrderItem();
            item.setOrderId(savedOrder.getOrderId());
            item.setProductId(summary.getProduct().getProductId());
            item.setQuantity(summary.getQuantity());
            item.setPrice(summary.getUnitTaxPrice());
            item.setCreatedAt(now);
            item.setUpdatedAt(now);
            orderItemRepository.save(item);
        }

        // 3. カート経由の場合はカートをクリア
        if (!isSinglePurchase) {
            cartRepository.deleteAll(cartItems);
        }

        return new OrderResult(savedOrder, summaries);
    }

    private void checkAndDecreaseStock(Product product, int qty, LocalDateTime now) {
        int currentStock = (product.getStock() != null) ? product.getStock() : 0;
        if (qty <= 0 || currentStock < qty) {
            throw new IllegalStateException("「" + product.getProductName() + "」の在庫が不足しています。");
        }
        product.setStock(currentStock - qty);
        product.setUpdatedAt(now);
        productRepository.save(product);
    }
}