package com.example.ec_site.user;

public class UserProfileForm {

    private String userName;
    private String userNameKana;
    private String phone;
    private String userAddress;

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserNameKana() { return userNameKana; }
    public void setUserNameKana(String userNameKana) { this.userNameKana = userNameKana; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getUserAddress() { return userAddress; }
    public void setUserAddress(String userAddress) { this.userAddress = userAddress; }
}