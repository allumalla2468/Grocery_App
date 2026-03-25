package com.example.grocery_app.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.grocery_app.R;
import com.example.grocery_app.api.RetrofitClass;

import com.example.grocery_app.databinding.ActivityLoginBinding;

import com.example.grocery_app.model.LoginResponse;
import com.example.grocery_app.utils.SessionManager;
import com.example.grocery_app.utils.Utils;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    SessionManager session;
    ActivityLoginBinding binding;


    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        session = new SessionManager(this);


        binding.btnLogin.setOnClickListener(view -> {
            if (valideData()) {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("mobileNumber", binding.etMobile.getText().toString());
                jsonObject.addProperty("password", binding.etPassword.getText().toString());

                observeLogin(jsonObject);
            }
        });


        binding.txtRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );
    }


    private void observeLogin(JsonObject jsonObject) {

        // SHOW LOADER
        binding.progressLogin.setVisibility(View.VISIBLE);
        binding.btnLogin.setEnabled(false);

        RetrofitClass retrofitClass = RetrofitClass.getRetrofit();
        retrofitClass.loginAuth(new Callback<LoginResponse>() {

            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {

                // HIDE LOADER
                binding.progressLogin.setVisibility(View.GONE);
                binding.btnLogin.setEnabled(true);

                if (!response.isSuccessful()) {
                    Toast.makeText(LoginActivity.this,
                            "Login failed: " + response.code(),
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                LoginResponse loginResponse = response.body();
                if (loginResponse == null) {
                    Toast.makeText(LoginActivity.this,
                            "Empty response from server",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                session.createLoginSession(
                        loginResponse.getUser().getId(),
                        binding.etMobile.getText().toString().trim(),
                        loginResponse.getToken()
                );
                session.saveToken(loginResponse.getToken());

                Toast.makeText(LoginActivity.this,
                        loginResponse.getMessage(),
                        Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {

                // HIDE LOADER
                binding.progressLogin.setVisibility(View.GONE);
                binding.btnLogin.setEnabled(true);

                Toast.makeText(LoginActivity.this,
                        "Error: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        }, jsonObject);
    }

    private boolean valideData() {
        if (binding.etMobile.getText().length() == 0) {
            binding.etMobile.setError("Please enter mobile number");
            binding.etMobile.requestFocus();
        } else if (binding.etPassword.getText().length() == 0) {
            binding.etPassword.setError("Please enter password");
            binding.etPassword.requestFocus();
        } else {
            return true;
        }
        return false;
    }

    @Override
    public void onBackPressed() {
    }
}
