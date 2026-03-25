package com.example.grocery_app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.grocery_app.R;
import com.example.grocery_app.adapters.ApiProductAdapter;
import com.example.grocery_app.api.RetrofitClass;
import com.example.grocery_app.model.ApiProduct;
import com.example.grocery_app.model.CartItem;
import com.example.grocery_app.model.CartResponse;
import com.example.grocery_app.model.WishlistItem;
import com.example.grocery_app.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
public class ProductsByCategoryActivity extends AppCompatActivity
        implements ApiProductAdapter.ProductCartListener {

    private RecyclerView recycler;
    private Button btnViewCart;
    private EditText etSearch;

    private ApiProductAdapter adapter;

    // ✅ Two lists: original + filtered
    private final List<ApiProduct> originalList = new ArrayList<>();
    private final List<ApiProduct> filteredList = new ArrayList<>();

    private String category;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products_by_category);

        btnViewCart = findViewById(R.id.btnViewCart);
        etSearch = findViewById(R.id.etSearch);

        session = new SessionManager(this);

        category = getIntent().getStringExtra("category");
        if (category == null) category = "";
        setTitle(category);

        recycler = findViewById(R.id.recyclerProducts);
        recycler.setLayoutManager(new GridLayoutManager(this, 2));

        // ✅ adapter works with filteredList
//        adapter = new ApiProductAdapter(filteredList, this, this);
        adapter = new ApiProductAdapter(filteredList, this, this, false);

        recycler.setAdapter(adapter);

        loadProducts();

        btnViewCart.setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class))
        );

        // ✅ Search filter
        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(android.text.Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterProducts(s.toString());
            }
        });
    }

    private void loadProducts() {
        String token = "Bearer " + session.getToken();

        RetrofitClass.getRetrofit().getProductsByCategory(token, new Callback<List<ApiProduct>>() {
            @Override
            public void onResponse(Call<List<ApiProduct>> call, Response<List<ApiProduct>> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(ProductsByCategoryActivity.this,
                            "Failed: " + response.code(), Toast.LENGTH_SHORT).show();
                    return;
                }

                originalList.clear();
                originalList.addAll(response.body());

                // ✅ initial render = full list
                filterProducts(etSearch.getText().toString());

                // ✅ load cart quantities after products loaded
                loadCartQty();
                loadWishlistIds();
            }

            @Override
            public void onFailure(Call<List<ApiProduct>> call, Throwable t) {
                Toast.makeText(ProductsByCategoryActivity.this,
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }, category);
    }

    private void filterProducts(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();

        filteredList.clear();

        if (q.isEmpty()) {
            filteredList.addAll(originalList);
        } else {
            for (ApiProduct p : originalList) {
                String title = p.getTitle() == null ? "" : p.getTitle().toLowerCase();
                if (title.contains(q)) {
                    filteredList.add(p);
                }
            }
        }

        adapter.notifyDataSetChanged();
    }

    private void loadCartQty() {
        if (!session.isLoggedIn()) {
            adapter.setCartQtyMap(null);
            return;
        }

        String token = "Bearer " + session.getToken();
        String userId = session.getUserId();

        RetrofitClass.getRetrofit().getCart(token, new Callback<CartResponse>() {
            @Override
            public void onResponse(Call<CartResponse> call, Response<CartResponse> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    adapter.setCartQtyMap(null);
                    return;
                }

                java.util.HashMap<String, Integer> map = new java.util.HashMap<>();

                if (response.body().getItems() != null) {
                    for (CartItem item : response.body().getItems()) {
                        if (item.getProduct() != null) {
                            map.put(item.getProduct().getId(), item.getQuantity());
                        }
                    }
                }

                adapter.setCartQtyMap(map);
            }

            @Override
            public void onFailure(Call<CartResponse> call, Throwable t) {
                adapter.setCartQtyMap(null);
            }
        }, userId);
    }


    private void loadWishlistIds() {

        if (!session.isLoggedIn()) return;

        String token = "Bearer " + session.getToken();

        RetrofitClass.getRetrofit().getWishlist(
                token,
                session.getUserId(),
                new Callback<List<WishlistItem>>() {
                    @Override
                    public void onResponse(Call<List<WishlistItem>> call,
                                           Response<List<WishlistItem>> response) {

                        if (!response.isSuccessful() || response.body() == null) return;

                        List<String> ids = new ArrayList<>();

                        for (WishlistItem item : response.body()) {
                            if (item.getProductId() != null)
                                ids.add(item.getProductId().getId());
                        }

                        adapter.setWishlistIds(ids);
                    }

                    @Override
                    public void onFailure(Call<List<WishlistItem>> call, Throwable t) {
                    }
                }
        );
    }

    @Override
    public void onCartChanged() {
        loadCartQty();
    }
}

