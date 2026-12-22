package com.example.ec_site.product;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SaleItemService {

    @Autowired
    private SaleItemRepository saleItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    public static class SaleCardDto {
        private final SaleItem saleItem;
        private final Product product;
        private final int salePrice;

        public SaleCardDto(SaleItem saleItem, Product product, int salePrice) {
            this.saleItem = saleItem;
            this.product = product;
            this.salePrice = salePrice;
        }

        public SaleItem getSaleItem() { return saleItem; }
        public Product getProduct() { return product; }
        public int getSalePrice() { return salePrice; }
    }

    public Map<Category, List<SaleCardDto>> getActiveSalesByCategory() {
        int currentMonth = LocalDate.now().getMonthValue();
        List<SaleItem> activeSales = saleItemRepository.findActiveSalesByMonth(currentMonth);

        Map<Integer, Category> categoryMap = new LinkedHashMap<>();
        for (Category category : categoryRepository.findAllByOrderByCategoryIdAsc()) {
            categoryMap.put(category.getCategoryId(), category);
        }

        Map<Category, List<SaleCardDto>> grouped = new LinkedHashMap<>();
        for (SaleItem sale : activeSales) {
            Product product = productRepository.findById(sale.getProductId()).orElse(null);
            if (product == null) {
                continue;
            }
            Category category = categoryMap.get(product.getCategoryId());
            if (category == null) {
                continue;
            }

            int baseTaxPrice = (product.getTaxPrice() != null)
                    ? product.getTaxPrice()
                    : (int) Math.floor((product.getPrice() != null ? product.getPrice() : 0) * 1.1);
            int rate = (sale.getDiscountRate() != null) ? sale.getDiscountRate() : 0;
            int salePrice = Math.max(0, (int) Math.floor(baseTaxPrice * (100 - rate) / 100.0));

            grouped.computeIfAbsent(category, k -> new ArrayList<>())
                    .add(new SaleCardDto(sale, product, salePrice));
        }
        return grouped;
    }
    
    public List<SaleCardDto> getRandomActiveSales(int limit) {
        int currentMonth = LocalDate.now().getMonthValue();
        List<SaleItem> activeSales = new ArrayList<>(saleItemRepository.findActiveSalesByMonth(currentMonth));
        Collections.shuffle(activeSales);

        List<SaleCardDto> result = new ArrayList<>();
        for (SaleItem sale : activeSales) {
            if (result.size() >= limit) {
                break;
            }
            Product product = productRepository.findById(sale.getProductId()).orElse(null);
            if (product == null) {
                continue;
            }

            int baseTaxPrice = (product.getTaxPrice() != null)
                    ? product.getTaxPrice()
                    : (int) Math.floor((product.getPrice() != null ? product.getPrice() : 0) * 1.1);
            int rate = (sale.getDiscountRate() != null) ? sale.getDiscountRate() : 0;
            int salePrice = Math.max(0, (int) Math.floor(baseTaxPrice * (100 - rate) / 100.0));

            result.add(new SaleCardDto(sale, product, salePrice));
        }
        return result;
    }
}