package com.example.grocery_app.model;

import com.google.gson.annotations.SerializedName;

public class SingleUserResponse {

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private UserData data;

    public String getMessage() { return message; }
    public UserData getData() { return data; }
}
