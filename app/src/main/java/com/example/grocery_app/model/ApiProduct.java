package com.example.grocery_app.model;

import com.google.gson.annotations.SerializedName;

public class ApiProduct {
    @SerializedName("_id")
    private String id;

    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("price")
    private int price;

    @SerializedName("category")
    private String category;

    @SerializedName("image")
    private String image;
    @SerializedName("stock")

    private String stock;
    @SerializedName("unit")

    private String unit;
    @SerializedName("netQuantity")

    private String netQuantity;

    private String brandName;
    private String shelfLife;
    private String countryOfOrigin;



    private String manufacturer;
    private boolean imported;



    public String getManufacturer() {
        return manufacturer;
    }

    public boolean isImported() {
        return imported;
    }

    private String dietaryPreference;

    private String disclaimer;

    public String getBrandName() {
        return brandName;
    }

    public String getShelfLife() {
        return shelfLife;
    }

    public String getCountryOfOrigin() {
        return countryOfOrigin;
    }

    public String getDietaryPreference() {
        return dietaryPreference;
    }

    public String getDisclaimer() {
        return disclaimer;
    }


    public String getNetQuantity() {
        return netQuantity;
    }

    public String getUnit() {
        return unit;
    }

    public String getStock() {
        return stock;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public String getImage() {
        return image;
    }
}
