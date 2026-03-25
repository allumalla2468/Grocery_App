package com.example.grocery_app.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Toast;

import com.example.grocery_app.R;
import com.example.grocery_app.adapters.ApiProductAdapter;
import com.example.grocery_app.api.RetrofitClass;
import com.example.grocery_app.model.ApiProduct;
import com.example.grocery_app.model.WishlistItem;
import com.example.grocery_app.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WishlistActivity extends AppCompatActivity {

    RecyclerView recycler;
    ApiProductAdapter adapter;
    List<ApiProduct> productList = new ArrayList<>();
    SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wishlist);

        session = new SessionManager(this);

        recycler = findViewById(R.id.recyclerWishlist);
        recycler.setLayoutManager(new GridLayoutManager(this, 2));

        adapter = new ApiProductAdapter(productList, this, null, true);
        recycler.setAdapter(adapter);

        loadWishlist();
    }

    private void loadWishlist() {

        String token = "Bearer " + session.getToken();

        RetrofitClass.getRetrofit().getWishlist(
                token,
                session.getUserId(),
                new Callback<List<WishlistItem>>() {


                    @Override
                    public void onResponse(Call<List<WishlistItem>> call, Response<List<WishlistItem>> response) {
                        if (!response.isSuccessful() || response.body() == null) return;

                        productList.clear();
                        List<String> ids = new ArrayList<>();

                        for (WishlistItem item : response.body()) {
                            ApiProduct p = item.getProductId();
                            productList.add(p);
                            ids.add(p.getId());
                        }

                        adapter.setWishlistIds(ids);
                        adapter.notifyDataSetChanged();
                    }


                    @Override
                    public void onFailure(Call<List<WishlistItem>> call, Throwable t) {
                        Toast.makeText(WishlistActivity.this,
                                "Error loading wishlist",
                                Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }
}
