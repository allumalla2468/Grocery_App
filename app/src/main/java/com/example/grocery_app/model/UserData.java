package com.example.grocery_app.model;

import com.google.gson.annotations.SerializedName;

public class UserData {

    @SerializedName("_id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("mobileNumber")
    private String mobileNumber;

    @SerializedName("email")
    private String email;

    @SerializedName("profileImage")
    private String profileImage;

    public String getId() { return id; }
    public String getName() { return name; }
    public String getMobileNumber() { return mobileNumber; }
    public String getEmail() { return email; }
    public String getProfileImage() { return profileImage; }
}
