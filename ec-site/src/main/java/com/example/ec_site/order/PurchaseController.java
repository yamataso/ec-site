package com.example.ec_site.order;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.ec_site.cart.Cart;
import com.example.ec_site.cart.CartService;
import com.example.ec_site.product.Product;
import com.example.ec_site.product.ProductService;
import com.example.ec_site.user.User;
import com.example.ec_site.user.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class PurchaseController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    // 税込単価を計算する共通処理（Cart.javaの仕様と統一）
    private int calcUnitTaxPrice(Product product) {
        if (product == null) {
            return 0;
        }
        if (product.getTaxPrice() != null) {
            return product.getTaxPrice();
        }
        int basePrice = (product.getPrice() != null) ? product.getPrice() : 0;
        return (int) Math.floor(basePrice * 1.1);
    }

    // 合計金額（税込）・合計個数をModelにセットする共通処理
    private boolean setPurchaseSummary(Integer userId, Integer productId, Integer quantity, Model model) {
        if (productId != null) {
            // 単品購入ルート
            Product product = productService.findProductById(productId);
            if (product == null) {
                return false;
            }
            int qty = (quantity != null && quantity > 0) ? quantity : 1;
            int totalTaxPrice = calcUnitTaxPrice(product) * qty;

            model.addAttribute("isSinglePurchase", true);
            model.addAttribute("singleProduct", product);
            model.addAttribute("singleQuantity", qty);
            model.addAttribute("totalQuantity", qty);
            model.addAttribute("totalTaxPrice", totalTaxPrice);
            return true;
        } else {
            // カート経由ルート
            List<Cart> cartList = cartService.findCartItemsByUserId(userId);
            if (cartList == null || cartList.isEmpty()) {
                return false;
            }
            model.addAttribute("isSinglePurchase", false);
            model.addAttribute("cartList", cartList);
            model.addAttribute("totalQuantity", cartService.getTotalQuantity(cartList));
            model.addAttribute("totalTaxPrice", cartService.getTotalTaxPrice(cartList));
            return true;
        }
    }

    @GetMapping("/purchase/detail")
    public String showPurchaseDetail(
            @RequestParam(value = "productId", required = false) Integer productId,
            @RequestParam(value = "quantity", required = false) Integer quantity,
            Principal principal,
            HttpSession session,
            Model model) {

        if (principal == null) {
            return "redirect:/login";
        }
        User user = userRepository.findByEmail(principal.getName());
        if (user == null) {
            return "redirect:/login";
        }

        // 確認画面の「編集」ボタンから戻ってきた場合は入力内容を復元
        PurchaseForm form = (PurchaseForm) session.getAttribute("purchaseForm");
        if (form == null) {
            form = new PurchaseForm();
            form.setPresetName(user.getUserName());
            form.setPresetAddress("未登録".equals(user.getUserAddress()) ? "" : user.getUserAddress());
        } else {
            // 名前が未設定の場合のみログインユーザー名を補完
            if (form.getPresetName() == null || form.getPresetName().isEmpty()) {
                form.setPresetName(user.getUserName());
            }
        }

        // クエリパラメータ指定がある場合は最新値で上書き
        if (productId != null) {
            form.setProductId(productId);
            form.setQuantity((quantity != null && quantity > 0) ? quantity : 1);
        }

        boolean hasItems = setPurchaseSummary(user.getUserId(), form.getProductId(), form.getQuantity(), model);
        if (!hasItems) {
            return "redirect:/cart";
        }

        model.addAttribute("purchaseForm", form);
        return "purchase_detail";
    }

    @PostMapping("/purchase/confirm")
    public String confirmPurchase(
            @ModelAttribute("purchaseForm") PurchaseForm form,
            Principal principal,
            HttpSession session,
            Model model) {

        if (principal == null) {
            return "redirect:/login";
        }
        User user = userRepository.findByEmail(principal.getName());
        if (user == null) {
            return "redirect:/login";
        }

        boolean hasItems = setPurchaseSummary(user.getUserId(), form.getProductId(), form.getQuantity(), model);
        if (!hasItems) {
            return "redirect:/cart";
        }

        session.setAttribute("purchaseForm", form);
        model.addAttribute("purchaseForm", form);
        return "purchase_confirm";
    }
    
    @Autowired
    private OrderService orderService;

    @PostMapping("/purchase/complete")
    public String completePurchase(
            Principal principal,
            HttpSession session,
            Model model) {

        if (principal == null) {
            return "redirect:/login";
        }
        User user = userRepository.findByEmail(principal.getName());
        if (user == null) {
            return "redirect:/login";
        }

        PurchaseForm form = (PurchaseForm) session.getAttribute("purchaseForm");
        if (form == null) {
            return "redirect:/cart";
        }

        try {
            OrderService.OrderResult result = orderService.placeOrder(user.getUserId(), form);

            // 完了後はセッションの入力保持データを破棄
            session.removeAttribute("purchaseForm");

            model.addAttribute("order", result.getOrder());
            model.addAttribute("orderItems", result.getItems());
            model.addAttribute("purchaseForm", form);
            return "purchase_complete";
        } catch (IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            setPurchaseSummary(user.getUserId(), form.getProductId(), form.getQuantity(), model);
            model.addAttribute("purchaseForm", form);
            return "purchase_confirm";
        }
    }
}