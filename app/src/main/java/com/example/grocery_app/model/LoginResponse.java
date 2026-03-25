package com.example.grocery_app.model;


// Top-level response
public class LoginResponse {
    private String message;
    private String token;

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    private int code;
    private String timestamp;
    private String traceId;
    private User user;

    // getters and setters

    public int getCode() { return code; }
    public String getTimestamp() { return timestamp; }
    public String getTraceId() { return traceId; }
    public User getUser() { return user; }
    public void setUser(User data) { this.user = data; }
}

