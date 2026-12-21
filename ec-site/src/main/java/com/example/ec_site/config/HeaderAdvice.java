package com.example.ec_site.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.ec_site.product.Category;
import com.example.ec_site.product.ProductService;

@ControllerAdvice
public class HeaderAdvice {

    @Autowired
    private ProductService productService;

    @ModelAttribute("headerCategories")
    public List<Category> headerCategories() {
        return productService.findAllCategories();
    }
}