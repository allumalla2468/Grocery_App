package com.example.grocery_app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE);
    }

    public void createLoginSession(String userId, String mobile, String token) {
        prefs.edit()
                .putBoolean("isLogin", true)
                .putString("userId", userId)
                .putString("mobile", mobile)
                .putString("token", token)
                .apply();
    }
    public void saveToken(String token) {
        prefs.edit().putString("token", token).apply();
    }

    public String getToken() {
        return prefs.getString("token", "");
    }


    public boolean isLoggedIn() {
        return prefs.getBoolean("isLogin", false);
    }

    public String getUserId() {
        return prefs.getString("userId", "");
    }

    public String getUserMobile() {
        return prefs.getString("mobile", "");
    }

    public void logout() {
        prefs.edit().clear().apply();
    }
}
