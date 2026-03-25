package com.example.grocery_app.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ApiOrder {

    @SerializedName("_id")
    private String id;

    private String userId;
    private List<OrderItem> items;
    private double totalAmount;
    private String paymentMethod;
    private String status;
    private String createdAt;

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public List<OrderItem> getItems() { return items; }
    public double getTotalAmount() { return totalAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
}
