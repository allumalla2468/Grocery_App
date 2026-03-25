package com.example.grocery_app.model;

public class WishlistItem {

    private String _id;
    private String userId;
    private ApiProduct productId;
    private String createdAt;

    public String getId() {
        return _id;
    }

    public String getUserId() {
        return userId;
    }

    public ApiProduct getProductId() {
        return productId;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
