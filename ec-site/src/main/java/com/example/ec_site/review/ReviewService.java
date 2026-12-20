package com.example.ec_site.review;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ReviewService {

    private static final String UPLOAD_DIR = "uploads/reviews";

    @Autowired
    private ReviewRepository reviewRepository;

    public List<Review> findByProductId(Integer productId) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
    }

    public String validate(ReviewForm form) {
        if (form.getDummyUserName() == null || form.getDummyUserName().trim().isEmpty()) {
            return "ユーザー名を入力してください。";
        }
        if (form.getRating() == null || form.getRating() < 1 || form.getRating() > 5) {
            return "評価は1〜5の範囲で選択してください。";
        }
        if (form.getEmail() == null || form.getEmail().trim().isEmpty()) {
            return "メールアドレスを入力してください。";
        }
        if (form.getComment() == null || form.getComment().trim().isEmpty()) {
            return "コメントを入力してください。";
        }
        if (form.getComment().length() > 300) {
            return "コメントは300文字以内で入力してください。";
        }
        return null;
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveReview(Integer userId, ReviewForm form, MultipartFile imageFile) throws IOException {
        String imgPath = "";
        if (imageFile != null && !imageFile.isEmpty()) {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String originalName = imageFile.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID().toString() + ext;
            Path targetPath = uploadPath.resolve(fileName);
            Files.copy(imageFile.getInputStream(), targetPath);
            imgPath = "/uploads/reviews/" + fileName;
        }

        LocalDateTime now = LocalDateTime.now();
        Review review = new Review();
        review.setUserId(userId);
        review.setProductId(form.getProductId());
        review.setRating(form.getRating());
        review.setComment(form.getComment().trim());
        review.setDummyUserName(form.getDummyUserName().trim());
        review.setReviewImgPath(imgPath);
        review.setCreatedAt(now);
        review.setUpdatedAt(now);

        reviewRepository.save(review);
    }
}