package com.example.grocery_app.activities;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import com.example.grocery_app.api.RetrofitClass;

import com.example.grocery_app.databinding.ActivityRegisterBinding;
import com.example.grocery_app.model.LoginResponse;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    ActivityRegisterBinding binding;


    String savedImagePath = "";  // internal saved file path

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());



        // ✅ FIX: use binding image view (DON'T use uninitialized imgProfile)
        binding.imgProfile.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, 101);
        });

        binding.btnRegister.setOnClickListener(v -> registerData());

        binding.txtLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(RegisterActivity.this,LoginActivity.class);
                startActivity(intent);

            }
        });

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 101 && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                savedImagePath = saveImageToInternal(uri);

                // ✅ FIX: set image using the original Uri (best)
                binding.imgProfile.setImageURI(uri);
            }
        }
    }

    private String saveImageToInternal(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            File file = new File(getFilesDir(), "profile_" + System.currentTimeMillis() + ".jpg");

            OutputStream outputStream = new FileOutputStream(file);
            byte[] buffer = new byte[4096];
            int read;

            while (inputStream != null && (read = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, read);
            }

            if (inputStream != null) inputStream.close();
            outputStream.close();

            return file.getAbsolutePath();

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    private void registerData() {

        String name = binding.etName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String mobile = binding.etMobile.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) ||
                TextUtils.isEmpty(mobile) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(savedImagePath)) {
            Toast.makeText(this, "Please select profile image", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ text parts as RequestBody
        RequestBody rbName = RequestBody.create(MediaType.parse("text/plain"), name);
        RequestBody rbEmail = RequestBody.create(MediaType.parse("text/plain"), email);
        RequestBody rbMobile = RequestBody.create(MediaType.parse("text/plain"), mobile);
        RequestBody rbPassword = RequestBody.create(MediaType.parse("text/plain"), password);

        // ✅ image part as MultipartBody.Part
        File imgFile = new File(savedImagePath);
        RequestBody imgBody = RequestBody.create(MediaType.parse("image/*"), imgFile);

        // IMPORTANT: server expects key = "profileImage"
        MultipartBody.Part profileImagePart =
                MultipartBody.Part.createFormData("profileImage", imgFile.getName(), imgBody);

        serviceRegister(rbName, rbEmail, rbMobile, rbPassword, profileImagePart);
    }

    private void serviceRegister(RequestBody name,
                                 RequestBody email,
                                 RequestBody mobileNumber,
                                 RequestBody password,
                                 MultipartBody.Part profileImage) {

        RetrofitClass retrofitClass = RetrofitClass.getRetrofit();

        retrofitClass.create(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(RegisterActivity.this,
                            "Registered Successfully", Toast.LENGTH_SHORT).show();

                    // TODO: navigate if needed
                     startActivity(new Intent(RegisterActivity.this, LoginActivity.class));

                } else {
                    Toast.makeText(RegisterActivity.this,
                            "Register failed: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(RegisterActivity.this,
                        "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        }, name, email, mobileNumber, password, profileImage);
    }
}
