package com.example.grocery_app.model;

import com.google.gson.annotations.SerializedName;

public class OrderItem {

    private String productId;
    private int quantity;
    private double price;

    @SerializedName("_id")
    private String id;

    public String getProductId() { return productId; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public String getId() { return id; }
}
