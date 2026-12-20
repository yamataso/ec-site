package com.example.ec_site.review;

import java.io.IOException;
import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.ec_site.product.Product;
import com.example.ec_site.product.ProductService;
import com.example.ec_site.user.User;
import com.example.ec_site.user.UserRepository;

@Controller
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/reviews/new")
    public String showReviewForm(
            @RequestParam("productId") Integer productId,
            Principal principal,
            Model model) {

        if (principal == null) {
            return "redirect:/login";
        }
        Product product = productService.findProductById(productId);
        if (product == null) {
            return "redirect:/top";
        }

        User user = userRepository.findByEmail(principal.getName());
        ReviewForm form = new ReviewForm();
        form.setProductId(productId);
        if (user != null) {
            form.setEmail(user.getEmail());
        }

        model.addAttribute("product", product);
        model.addAttribute("reviewForm", form);
        return "review_form";
    }

    @PostMapping("/reviews")
    public String submitReview(
            @ModelAttribute("reviewForm") ReviewForm form,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            Principal principal,
            Model model) {

        if (principal == null) {
            return "redirect:/login";
        }
        User user = userRepository.findByEmail(principal.getName());
        if (user == null) {
            return "redirect:/login";
        }

        Product product = productService.findProductById(form.getProductId());
        if (product == null) {
            return "redirect:/top";
        }

        String errorMessage = reviewService.validate(form);
        if (errorMessage != null) {
            model.addAttribute("errorMessage", errorMessage);
            model.addAttribute("product", product);
            model.addAttribute("reviewForm", form);
            return "review_form";
        }

        try {
            reviewService.saveReview(user.getUserId(), form, imageFile);
        } catch (IOException e) {
            model.addAttribute("errorMessage", "画像の保存に失敗しました。もう一度お試しください。");
            model.addAttribute("product", product);
            model.addAttribute("reviewForm", form);
            return "review_form";
        }

        return "redirect:/product/" + form.getProductId();
    }
}