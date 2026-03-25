package com.example.grocery_app.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.grocery_app.R;
import com.example.grocery_app.adapters.OrderApiAdapter;
import com.example.grocery_app.api.RetrofitClass;
import com.example.grocery_app.model.ApiOrder;
import com.example.grocery_app.model.OrderHistoryResponse;
import com.example.grocery_app.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderHistoryActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ImageView empty_image;
    TextView txtEmpty;

    SessionManager session;

    OrderApiAdapter adapter;
    List<ApiOrder> orderList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_order_history);

        recyclerView = findViewById(R.id.recyclerOrders);
        txtEmpty = findViewById(R.id.txtEmpty);
        empty_image = findViewById(R.id.empty_image);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setSelectedItemId(R.id.nav_orders); // ✅ orders tab

        bottomNav.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                return true;
            }

            if (id == R.id.nav_orders) {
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
                startActivity(intent);
                return true;
            }

            return false;
        });

        session = new SessionManager(this);

        adapter = new OrderApiAdapter(orderList);
        recyclerView.setAdapter(adapter);

        loadOrderHistory();
    }

    private void loadOrderHistory() {

        String userId = session.getUserId();
        String token = "Bearer " + session.getToken();

        if (userId == null || userId.isEmpty()) {
            Toast.makeText(this, "User not found. Login again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        RetrofitClass.getRetrofit().getOrderHistory(token, new Callback<OrderHistoryResponse>() {
            @Override
            public void onResponse(Call<OrderHistoryResponse> call, Response<OrderHistoryResponse> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    showEmpty(true);
                    Toast.makeText(OrderHistoryActivity.this, "Failed: " + response.code(), Toast.LENGTH_SHORT).show();
                    return;
                }

                List<ApiOrder> data = response.body().getData();

                orderList.clear();
                if (data != null) orderList.addAll(data);

                adapter.notifyDataSetChanged();

                showEmpty(orderList.isEmpty());
            }

            @Override
            public void onFailure(Call<OrderHistoryResponse> call, Throwable t) {
                showEmpty(true);
                Toast.makeText(OrderHistoryActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }, userId);
    }

    private void showEmpty(boolean isEmpty) {
        if (isEmpty) {
            txtEmpty.setVisibility(View.VISIBLE);
            empty_image.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            txtEmpty.setVisibility(View.GONE);
            empty_image.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
