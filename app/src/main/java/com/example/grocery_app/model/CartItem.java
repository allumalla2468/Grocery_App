package com.example.grocery_app.model;

import com.google.gson.annotations.SerializedName;

public class CartItem {

    @SerializedName("_id")
    private String id;

    @SerializedName("productId")
    private ApiProduct product;   // ✅ product object

    @SerializedName("quantity")
    private int quantity;

    public String getId() { return id; }
    public ApiProduct getProduct() { return product; }
    public int getQuantity() { return quantity; }

    public void setQuantity(int q) { this.quantity = q; }
}
