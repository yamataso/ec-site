package com.example.ec_site.product;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.ec_site.review.ReviewService;

@Controller
public class ProductController {

    @Autowired
    private ProductService productService;

    // TOP画面表示
    @GetMapping({"/top", "/"})
    public String showTop(Model model) {
        model.addAttribute("productList", productService.findAllProducts());
        return "top"; 
    }

    // 【実装】商品詳細画面の表示（/product/1, /product/2 などのURLに対応）
    @Autowired
    private ReviewService reviewService; // import com.example.ec_site.review.ReviewService;

    @GetMapping("/product/{id}")
    public String showProductDetail(@PathVariable("id") Integer id, Model model) {
        Product product = productService.findProductById(id);
        model.addAttribute("product", product);
        model.addAttribute("reviewList", reviewService.findByProductId(id));
        return "product_detail";
    }
    
}