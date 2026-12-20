package com.example.ec_site.review;

public class ReviewForm {

    private Integer productId;
    private String dummyUserName;
    private Integer rating = 5;
    private String email;
    private String comment;

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public String getDummyUserName() { return dummyUserName; }
    public void setDummyUserName(String dummyUserName) { this.dummyUserName = dummyUserName; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}