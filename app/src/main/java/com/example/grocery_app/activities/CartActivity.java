package com.example.grocery_app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.grocery_app.R;
import com.example.grocery_app.adapters.CartApiAdapter;
import com.example.grocery_app.api.RetrofitClass;
import com.example.grocery_app.model.CartItem;
import com.example.grocery_app.model.CartResponse;
import com.example.grocery_app.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartActivity extends AppCompatActivity implements CartApiAdapter.CartListener {

    RecyclerView recyclerCart;
    TextView txtTotal;
    LinearLayout layoutEmpty;

    Button btnPlaceOrder,btnAddMore;
    SessionManager session;

    private final List<CartItem> cartList = new ArrayList<>();
    private CartApiAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        recyclerCart = findViewById(R.id.recyclerCart);
        txtTotal = findViewById(R.id.txtTotal);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        btnAddMore = findViewById(R.id.btnAddMore);


        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());


        session = new SessionManager(this);


//        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
//        bottomNav.setSelectedItemId(R.id.nav_cart);


//        bottomNav.setOnItemSelectedListener(item -> {
//
//            int id = item.getItemId();
//
//            if (id == R.id.nav_home) {
//                startActivity(new Intent(this, MainActivity.class));
//                return true;
//            }
//
//            if (id == R.id.nav_orders) {
//                startActivity(new Intent(this, OrderHistoryActivity.class));
//
//                return true;
//            }
//
//            if (id == R.id.nav_cart) {
//
//                return true;
//            }
//
//            if (id == R.id.nav_profile) {
//                startActivity(new Intent(this, ProfileActivity.class));
//                return true;
//            }
//
//            return false;
//        });


        btnPlaceOrder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(CartActivity.this,AddressActivity.class);
                startActivity(intent);

            }
        });

        btnAddMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(CartActivity.this,MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);

            }
        });

        recyclerCart.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartApiAdapter(cartList, this, this);
        recyclerCart.setAdapter(adapter);

        loadCart();



    }

    private void loadCart() {
        String userId = session.getUserId();
        if (userId == null || userId.isEmpty()) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String token = "Bearer " + session.getToken();

        RetrofitClass.getRetrofit().getCart(token,new Callback<CartResponse>() {
            @Override
            public void onResponse(Call<CartResponse> call, Response<CartResponse> response) {

                if (!response.isSuccessful() ) {
                    Toast.makeText(CartActivity.this, "Failed: " + response.code(), Toast.LENGTH_SHORT).show();
                    return;
                }
                if(response.body() == null){
                    Toast.makeText(CartActivity.this, "Cart is Empty: " + response.code(), Toast.LENGTH_LONG).show();
                    toggleEmpty();

                    return;
                }

                cartList.clear();
                if (response.body().getItems() != null) {
                    cartList.addAll(response.body().getItems());
                }

                adapter.notifyDataSetChanged();
                updateTotal();
                toggleEmpty();
            }

            @Override
            public void onFailure(Call<CartResponse> call, Throwable t) {
                Toast.makeText(CartActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }, userId);
    }

    private void updateTotal() {
        long total = 0;
        for (CartItem item : cartList) {
            if (item.getProduct() != null) {
                total += (long) item.getQuantity() * item.getProduct().getPrice();
            }
        }
        txtTotal.setText("Total: ₹" + total);
    }

    private void toggleEmpty() {
        boolean empty = cartList.isEmpty();
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerCart.setVisibility(empty ? View.GONE : View.VISIBLE);
        txtTotal.setVisibility(empty ? View.GONE : View.VISIBLE);
        btnAddMore.setVisibility(empty ? View.GONE : View.VISIBLE);
        btnPlaceOrder.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(CartActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(intent);
    }

    // ✅ adapter calls this after update/remove
    @Override
    public void onCartChanged() {
        loadCart(); // simplest + always correct
    }
}
