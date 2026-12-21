package com.example.ec_site.product;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CompanyRepository companyRepository;

    public List<Product> findAllProducts() {
        return productRepository.findAll();
    }

    public Product findProductById(Integer id) {
        return productRepository.findById(id).orElse(null);
    }

    public List<Category> findAllCategories() {
        return categoryRepository.findAllByOrderByCategoryIdAsc();
    }

    public Map<Integer, String> getCompanyNameMap() {
        Map<Integer, String> map = new HashMap<>();
        for (Company company : companyRepository.findAll()) {
            map.put(company.getCompanyId(), company.getCompanyName());
        }
        return map;
    }

    public List<Product> searchProducts(String keyword, Integer categoryId) {
        String trimmed = (keyword != null) ? keyword.trim() : "";
        return productRepository.searchProducts(trimmed, categoryId);
    }
}