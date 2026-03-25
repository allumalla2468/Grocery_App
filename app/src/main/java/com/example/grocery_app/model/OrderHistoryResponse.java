package com.example.grocery_app.model;

import java.util.List;

public class OrderHistoryResponse {
    private String message;
    private List<ApiOrder> data;

    public String getMessage() { return message; }
    public List<ApiOrder> getData() { return data; }
}
