package com.example.grocery_app.model;

import com.google.gson.annotations.SerializedName;

public class ApiAddress {

    @SerializedName("_id")
    private String id;

    private String userId;
    private String fullName;
    private String phone;

    // NOTE: your backend key is "adressLine" (spelling)
    @SerializedName("adressLine")
    private String adressLine;

    private String city;
    private String state;
    private String pincode;

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getAdressLine() { return adressLine; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getPincode() { return pincode; }
}
