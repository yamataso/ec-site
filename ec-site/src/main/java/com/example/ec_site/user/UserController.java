package com.example.ec_site.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    // ログイン画面の表示
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // ユーザー新規登録画面の表示
    @GetMapping("/user_register")
    public String createInput(Model model) {
        model.addAttribute("userRegisterForm", new UserRegisterForm());
        return "user_register";
    }

    // ユーザー新規登録の処理
    @PostMapping("/user_register")
    public String userRegisterComplete(@ModelAttribute("userRegisterForm") UserRegisterForm form, Model model) {
        String errorMessage = userService.registerUser(form);

        if (errorMessage != null) {
            model.addAttribute("error", errorMessage);
            return "user_register";
        }

        return "redirect:/login";
    }
}