package com.example.grocery_app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.grocery_app.R;
import com.example.grocery_app.adapters.ApiCategoryAdapter;
import com.example.grocery_app.api.RetrofitClass;
import com.example.grocery_app.model.ApiCategory;
import com.example.grocery_app.model.ApiProduct;
import com.example.grocery_app.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerCategory;
    private Button btnOrderHistory;

    private ApiCategoryAdapter apiCategoryAdapter;
    private final List<ApiCategory> categoryList = new ArrayList<>();

    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        session = new SessionManager(this);
        String token = session.getToken();
        Log.d("TOKEN", token);


        // ✅ OPTIONAL (recommended)
        if (!session.isLoggedIn()) {
            Intent i = new Intent(this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            finish();
            return;
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_home);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) return true;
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
                Intent intent = new Intent(this, ProfileActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);;
                return true;
            }
            return false;
        });

        btnOrderHistory = findViewById(R.id.btnOrderHistory);
        btnOrderHistory.setOnClickListener(v ->
                startActivity(new Intent(this, OrderHistoryActivity.class))
        );

        recyclerCategory = findViewById(R.id.recyclerCategory);
        recyclerCategory.setLayoutManager(new GridLayoutManager(this, 2));

        // ✅ Only API adapter
        apiCategoryAdapter = new ApiCategoryAdapter(categoryList, this);
        recyclerCategory.setAdapter(apiCategoryAdapter);

        // ✅ Load categories from products API
        loadCategoriesFromApi();
    }

    private void loadCategoriesFromApi() {
        String token = "Bearer " + session.getToken();

        RetrofitClass.getRetrofit().getAllProducts(token, new Callback<List<ApiProduct>>() {
            @Override
            public void onResponse(Call<List<ApiProduct>> call, Response<List<ApiProduct>> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(MainActivity.this, "Failed: " + response.code(), Toast.LENGTH_SHORT).show();
                    return;
                }

                // ✅ Unique categories
                LinkedHashMap<String, Boolean> map = new LinkedHashMap<>();
                for (ApiProduct p : response.body()) {
                    if (p.getCategory() == null) continue;
                    map.put(p.getCategory(), true);
                }

                categoryList.clear();

                for (String cat : map.keySet()) {
                    categoryList.add(new ApiCategory(cat, getCategoryImage(cat)));
                }

                apiCategoryAdapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<List<ApiProduct>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private int getCategoryImage(String category) {

        if (category == null) return R.drawable.fruits;

        String c = category.trim().toLowerCase();

        switch (c) {
            case "Meat & Fish":
            case "meat & fish":
                return R.drawable.meat_and_seafood;

            case "spices":
                return R.drawable.masalas;

            case "beverages":
                return R.drawable.beverages;

            case "bakery":
                return R.drawable.bakery;

//            case "mobiles":
//            case "mobile":
//                return R.drawable.mobiles;

            case "vegetables":
            case "vegetable":
                return R.drawable.vegitables;

            case "fruits":
            case "fruit":
                return R.drawable.fruits1;

            default:
                return R.drawable.fruits; // fallback
        }
    }


    @Override
    public void onBackPressed() {
    }
}
