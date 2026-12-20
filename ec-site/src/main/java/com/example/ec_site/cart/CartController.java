package com.example.ec_site.cart;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.ec_site.product.Product;
import com.example.ec_site.product.ProductService;
import com.example.ec_site.user.User;
import com.example.ec_site.user.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserRepository userRepository;

    // ログイン中のユーザーIDを取得するメソッド
    private Integer getLoginUserId(Principal principal) {
        if (principal == null) {
            return null;
        }
        User user = userRepository.findByEmail(principal.getName());
        if (user == null) {
            return null;
        }
        return user.getUserId();
    }

    // 「カートに入れる」ボタンを押したときの処理
    @PostMapping("/cart_add")
    public String addCart(
            @RequestParam("productId") Integer productId,
            @RequestParam("quantity") Integer quantity,
            Principal principal,
            HttpSession session,
            Model model) {

        // 1. 商品を探す
        Product product = productService.findProductById(productId);
        if (product == null) {
            return "redirect:/top";
        }

        // 2. ログイン中のユーザーIDを取得
        Integer userId = getLoginUserId(principal);

        // 合計金額の計算用
        int totalAmount = 0;

        if (userId != null) {
            // ログイン済みならDBのcartsテーブルに追加して合計を計算
            cartService.addToCart(userId, productId, quantity);
            List<Cart> cartList = cartService.findCartItemsByUserId(userId);
            totalAmount = cartService.getTotalTaxPrice(cartList);
        } else {
            // ログイン情報が取れない場合でも画面表示が落ちないように仮計算
            totalAmount = product.getPrice() * quantity;
        }

        // 3. カート追加画面（cart_add.html）へ渡すデータをセット
        model.addAttribute("addedProduct", product);
        model.addAttribute("addedQuantity", quantity);
        model.addAttribute("totalAmount", totalAmount);

        return "cart_add";
    }

    // 数量変更の処理
    @PostMapping("/cart/update")
    public String updateQuantity(
            @RequestParam("cartId") Integer cartId,
            @RequestParam("quantity") Integer quantity,
            Principal principal) {

        Integer userId = getLoginUserId(principal);
        if (userId != null) {
            cartService.updateQuantity(cartId, userId, quantity);
        }
        return "redirect:/cart";
    }

    // 削除ボタンの処理
    @PostMapping("/cart/delete")
    public String deleteItem(
            @RequestParam("cartId") Integer cartId,
            Principal principal) {

        Integer userId = getLoginUserId(principal);
        if (userId != null) {
            cartService.deleteCartItem(cartId, userId);
        }
        return "redirect:/cart";
    }
    
    //カートに移動や更新・削除後のリダイレクト先としてつかえるようにする
    @GetMapping("/cart")
    public String showCartDetail(Principal principal, Model model) {
        Integer userId = getLoginUserId(principal);
        if (userId == null) {
            return "redirect:/login";
        }
        List<Cart> cartList = cartService.findCartItemsByUserId(userId);
        model.addAttribute("cartList", cartList);
        model.addAttribute("totalQuantity", cartService.getTotalQuantity(cartList));
        model.addAttribute("totalPrice", cartService.getTotalPrice(cartList));
        model.addAttribute("totalTaxPrice", cartService.getTotalTaxPrice(cartList));
        return "cart_detail";
    }
}