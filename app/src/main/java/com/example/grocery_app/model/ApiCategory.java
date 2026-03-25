package com.example.grocery_app.model;
public class ApiCategory {
    private String name;
    private int imageRes;

    public ApiCategory(String name, int imageRes) {
        this.name = name;
        this.imageRes = imageRes;
    }

    public String getName() { return name; }
    public int getImageRes() { return imageRes; }
}

