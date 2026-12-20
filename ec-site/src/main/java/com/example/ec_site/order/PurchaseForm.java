package com.example.ec_site.order;

public class PurchaseForm {

    // 受け取り場所（"preset"：登録情報を使用、"custom"：別の受け取り場所を指定）
    private String addressOption = "preset";

    // 枠1（登録情報ベース）
    private String presetName;
    private String presetAddress;
    private String presetApartment;

    // 枠2（別の受け取り場所）
    private String customName;
    private String customAddress;
    private String customApartment;

    // お支払い情報（"card1" / "card2"）
    private String paymentOption = "card1";
    private String cardNumber1;
    private String expiry1;
    private String cardNumber2;
    private String expiry2;

    // 単品購入の場合の商品ID・数量（カート経由の場合は null）
    private Integer productId;
    private Integer quantity;

    // 確認画面・注文登録用に、選択された受け取り先の名前を返す
    public String getSelectedName() {
        return "custom".equals(addressOption) ? customName : presetName;
    }

    // 選択された受け取り先の住所を返す
    public String getSelectedAddress() {
        return "custom".equals(addressOption) ? customAddress : presetAddress;
    }

    // 選択されたアパート名等を返す
    public String getSelectedApartment() {
        return "custom".equals(addressOption) ? customApartment : presetApartment;
    }

    // 選択されたカード番号を返す
    public String getSelectedCardNumber() {
        return "card2".equals(paymentOption) ? cardNumber2 : cardNumber1;
    }

    // 選択された有効期限を返す
    public String getSelectedExpiry() {
        return "card2".equals(paymentOption) ? expiry2 : expiry1;
    }

    // --- getter / setter ---
    public String getAddressOption() { return addressOption; }
    public void setAddressOption(String addressOption) { this.addressOption = addressOption; }

    public String getPresetName() { return presetName; }
    public void setPresetName(String presetName) { this.presetName = presetName; }

    public String getPresetAddress() { return presetAddress; }
    public void setPresetAddress(String presetAddress) { this.presetAddress = presetAddress; }

    public String getPresetApartment() { return presetApartment; }
    public void setPresetApartment(String presetApartment) { this.presetApartment = presetApartment; }

    public String getCustomName() { return customName; }
    public void setCustomName(String customName) { this.customName = customName; }

    public String getCustomAddress() { return customAddress; }
    public void setCustomAddress(String customAddress) { this.customAddress = customAddress; }

    public String getCustomApartment() { return customApartment; }
    public void setCustomApartment(String customApartment) { this.customApartment = customApartment; }

    public String getPaymentOption() { return paymentOption; }
    public void setPaymentOption(String paymentOption) { this.paymentOption = paymentOption; }

    public String getCardNumber1() { return cardNumber1; }
    public void setCardNumber1(String cardNumber1) { this.cardNumber1 = cardNumber1; }

    public String getExpiry1() { return expiry1; }
    public void setExpiry1(String expiry1) { this.expiry1 = expiry1; }

    public String getCardNumber2() { return cardNumber2; }
    // バグ修正：this.expiry2 ではなく this.cardNumber2 に代入
    public void setCardNumber2(String cardNumber2) { this.cardNumber2 = cardNumber2; }

    public String getExpiry2() { return expiry2; }
    public void setExpiry2(String expiry2) { this.expiry2 = expiry2; }

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}