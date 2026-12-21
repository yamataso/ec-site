package com.example.ec_site.user;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 登録処理を行い、エラーがあればメッセージを返す（正常時は null）
    public String registerUser(UserRegisterForm form) {
        if (form.getPassword() == null || !form.getPassword().equals(form.getConfirmPassword())) {
            return "パスワードが一致しません。";
        }

        User user = new User();
        user.setUserName(form.getUserName());
        user.setUserNameKana("");
        user.setPhone("");
        user.setEmail(form.getEmail());
        user.setPasswords(passwordEncoder.encode(form.getPassword()));
        user.setUserAddress("未登録");

        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        userRepository.save(user);
        return null;
    }
    
    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public String updateProfile(String email, UserProfileForm form) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            return "ユーザー情報が見つかりませんでした。";
        }
        if (form.getUserName() == null || form.getUserName().trim().isEmpty()) {
            return "名前を入力してください。";
        }

        user.setUserName(form.getUserName().trim());
        user.setUserNameKana(form.getUserNameKana() != null ? form.getUserNameKana().trim() : "");
        user.setPhone(form.getPhone() != null ? form.getPhone().trim() : "");
        user.setUserAddress(form.getUserAddress() != null && !form.getUserAddress().trim().isEmpty()
                ? form.getUserAddress().trim() : "未登録");
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);
        return null;
    }
}