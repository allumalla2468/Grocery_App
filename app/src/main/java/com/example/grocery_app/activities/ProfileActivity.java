package com.example.grocery_app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.grocery_app.R;
import com.example.grocery_app.api.RetrofitClass;
import com.example.grocery_app.model.SingleUserResponse;
import com.example.grocery_app.model.UserData;
import com.example.grocery_app.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    Button logout;
    ImageView imgProfile;
    TextView name, phone;
    LinearLayout cartLayout, ordersLayout, wishListLayout;
    SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        logout = findViewById(R.id.btnlogout);
        imgProfile = findViewById(R.id.imgProfile);
        name = findViewById(R.id.name);
        phone = findViewById(R.id.phone);
        ordersLayout = findViewById(R.id.ordersLayout);
        cartLayout = findViewById(R.id.cartLayout);
        wishListLayout = findViewById(R.id.wishListLayout);

        session = new SessionManager(this);

        // ✅ If not logged in, go login
        if (!session.isLoggedIn()) {
            openLogin();
            return;
        }

        // ✅ Call API
        loadProfile();

        logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                session.logout();
                openLogin();
            }
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_profile);

        bottomNav.setOnItemSelectedListener(item -> {

            int id = item.getItemId();


            if (id == R.id.nav_home) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                return true;
            }


            if (id == R.id.nav_orders) {
                Intent intent = new Intent(this, OrderHistoryActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                return true;
            }

            if (id == R.id.nav_cart) {
                Intent intent = new Intent(this, CartActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                return true;
            }

            if (id == R.id.nav_profile) {
                return true;
            }

            return false;
        });


        cartLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(ProfileActivity.this, CartActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
            }
        });

        ordersLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(ProfileActivity.this, OrderHistoryActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                startActivity(intent);
            }
        });

        wishListLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(ProfileActivity.this, WishlistActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
            }
        });
    }

    private void loadProfile() {

        String userId = session.getUserId();
        String token = "Bearer " + session.getToken();

        RetrofitClass.getRetrofit().getSingleUser(token, new Callback<SingleUserResponse>() {
            @Override
            public void onResponse(Call<SingleUserResponse> call,
                                   Response<SingleUserResponse> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(ProfileActivity.this,
                            "Failed: " + response.code(), Toast.LENGTH_SHORT).show();
                    return;
                }

                UserData user = response.body().getData();
                if (user == null) return;

                name.setText(user.getName());
                phone.setText(user.getMobileNumber());

                String imgPath = user.getProfileImage();

                if (imgPath != null && !imgPath.isEmpty()) {

                    // ✅ FIX WINDOWS PATH
                    imgPath = imgPath.replace("\\", "/");

//                    https://e-commerce-1-7acq.onrender.com/uploads/profile/yourimage.jpg

                    // ✅ BUILD FULL URL
                    String fullUrl =
                            "https://e-commerce-1-7acq.onrender.com/" + imgPath;

                    Glide.with(ProfileActivity.this)
                            .load(fullUrl)
                            .placeholder(R.drawable.baseline_person_add_alt_1_24)
                            .error(R.drawable.baseline_person_add_alt_1_24)
                            .circleCrop()
                            .into(imgProfile);

                } else {
                    imgProfile.setImageResource(
                            R.drawable.baseline_person_add_alt_1_24
                    );
                }
            }

            @Override
            public void onFailure(Call<SingleUserResponse> call, Throwable t) {
                Toast.makeText(ProfileActivity.this,
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }, userId);
    }

    private void openLogin() {
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
