//　パッケージ宣言
package com.example.ec_site.cart;
/* インポート文
 * カートリスト管理用のList/ArrayList、SpringMVCのコントローラーや
 * リクエスト受け取り・画面受け渡し用の機能、商品情報を扱うProduct/ProductService
 * そして、セッションを扱うHttpSessionをクラス内でりようできるように読み込んでいる。
 */
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.ec_site.product.Product;
import com.example.ec_site.product.ProductService;

import jakarta.servlet.http.HttpSession;
/* クラス宣言と@Controllerアノテーション
 * CartControllerというクラスを定義し、
 * ＠ContorollerをつけることでSpringに「Httpリクエストを受け付けて画面(ビュー名)を返すコントローラー
 * として認識・管理させている。
 */
@Controller
public class CartController {

    @Autowired
    private ProductService productService;

    @PostMapping("/cart/add")
    public String addToCart(
            @RequestParam("productId") Integer productId,
            @RequestParam("quantity") int quantity,
            HttpSession session,
            Model model) {

        Product product = productService.findProductById(productId);
        if (product == null) {
            return "redirect:/top";
        }

        @SuppressWarnings("unchecked")
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
        }

        boolean exists = false;
        for (CartItem item : cart) {
            if (item.getProduct().getProductId().equals(productId)) {
                item.setQuantity(item.getQuantity() + quantity);
                exists = true;
                break;
            }
        }
        if (!exists) {
            cart.add(new CartItem(product, quantity));
        }

        session.setAttribute("cart", cart);

        int totalAmount = 0;
        for (CartItem item : cart) {
            totalAmount += item.getSubtotal();
        }

        model.addAttribute("addedProduct", product);
        model.addAttribute("addedQuantity", quantity);
        model.addAttribute("totalAmount", totalAmount);

        return "cart_add";
    }
}