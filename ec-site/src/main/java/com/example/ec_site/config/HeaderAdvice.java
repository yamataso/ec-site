package com.example.ec_site.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.ec_site.product.Category;
import com.example.ec_site.product.CategoryRepository;

import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class HeaderAdvice {

    @Autowired
    private CategoryRepository categoryRepository;

    @ModelAttribute("headerCategories")
    public List<Category> headerCategories() {
        return categoryRepository.findAllByOrderByCategoryIdAsc();
    }

    @ModelAttribute("headerUserName")
    public String headerUserName(HttpSession session) {
        if (session != null) {
            Object loginUser = session.getAttribute("loginUser");
            String resolvedFromSession = extractUserName(loginUser);
            if (resolvedFromSession != null && !resolvedFromSession.isBlank()) {
                return resolvedFromSession;
            }
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            Object principal = auth.getPrincipal();
            String resolvedFromPrincipal = extractUserName(principal);
            if (resolvedFromPrincipal != null && !resolvedFromPrincipal.isBlank()) {
                return resolvedFromPrincipal;
            }
            if (auth.getName() != null && !auth.getName().isBlank()) {
                return auth.getName();
            }
        }

        return "ゲスト";
    }

    private String extractUserName(Object target) {
        if (target == null) {
            return null;
        }
        if (target instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        }
        if (target instanceof String str && !str.isBlank()) {
            return str;
        }
        return null;
    }
}