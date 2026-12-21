package com.example.ec_site.user;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpSession;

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
    
 // マイページ画面の表示
    @GetMapping("/mypage")
    public String showMyPage(Principal principal, HttpSession session, Model model) {
        if (principal == null) {
            return "redirect:/login";
        }
        User user = userService.findByEmail(principal.getName());
        if (user == null) {
            return "redirect:/login";
        }

        // ヘッダー表示のユーザー名と同期
        session.setAttribute("loginUser", user);

        UserProfileForm form = new UserProfileForm();
        form.setUserName(user.getUserName());
        form.setUserNameKana(user.getUserNameKana());
        form.setPhone(user.getPhone());
        form.setUserAddress("未登録".equals(user.getUserAddress()) ? "" : user.getUserAddress());

        model.addAttribute("user", user);
        model.addAttribute("profileForm", form);
        return "mypage";
    }

    // マイページ情報の更新
    @PostMapping("/mypage/update")
    public String updateMyPage(
            @ModelAttribute("profileForm") UserProfileForm form,
            Principal principal,
            HttpSession session,
            Model model) {

        if (principal == null) {
            return "redirect:/login";
        }

        String errorMessage = userService.updateProfile(principal.getName(), form);
        User user = userService.findByEmail(principal.getName());

        if (errorMessage != null) {
            model.addAttribute("errorMessage", errorMessage);
            model.addAttribute("user", user);
            model.addAttribute("profileForm", form);
            return "mypage";
        }

        session.setAttribute("loginUser", user);
        model.addAttribute("successMessage", "会員情報を更新しました。");
        model.addAttribute("user", user);
        model.addAttribute("profileForm", form);
        return "mypage";
    }
}