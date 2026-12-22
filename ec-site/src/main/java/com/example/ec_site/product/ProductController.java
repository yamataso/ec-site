package com.example.ec_site.product;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.ec_site.review.ReviewService;

@Controller
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private SaleItemService saleItemService;

    @GetMapping({"/top", "/"})
    public String showTop(Model model) {
        model.addAttribute("saleItems", saleItemService.getRandomActiveSales(5));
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
    
    @GetMapping("/product/search")
    public String searchProducts(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            Model model) {

        List<Product> products = productService.searchProducts(keyword, categoryId);
        model.addAttribute("productList", products);
        model.addAttribute("companyNameMap", productService.getCompanyNameMap());
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("resultCount", products.size());
        return "product_list";
    }
    
}