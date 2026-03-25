package com.example.grocery_app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.grocery_app.R;
import com.example.grocery_app.api.RetrofitClass;
import com.example.grocery_app.model.ApiProduct;
import com.example.grocery_app.model.SimpleMessageResponse;
import com.example.grocery_app.utils.SessionManager;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailsActivity extends AppCompatActivity {

    ImageView imgProduct;
    TextView txtTitle, txtPrice, txtQuantity, txtStock;
    TextView txtDescription;
    TextView txtBrand, txtShelfLife, txtCountry, txtDiet;
    TextView txtSellerName, txtSellerAddress, txtCustomerCare;
    TextView txtDisclaimer;
    Button btnAddCart;

    SessionManager session;
    String productId;
    ApiProduct product;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_details);

        session = new SessionManager(this);

        productId = getIntent().getStringExtra("productId");
        if (productId == null || productId.isEmpty()) {
            Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadProductDetails();
    }

    private void initViews() {

        imgProduct = findViewById(R.id.imgProduct);

        txtTitle = findViewById(R.id.txtTitle);
        txtPrice = findViewById(R.id.txtPrice);
        txtQuantity = findViewById(R.id.txtQuantity);
        txtStock = findViewById(R.id.txtStock);

        txtDescription = findViewById(R.id.txtDescription);

        txtBrand = findViewById(R.id.txtBrand);
        txtShelfLife = findViewById(R.id.txtShelfLife);
        txtCountry = findViewById(R.id.txtCountry);
        txtDiet = findViewById(R.id.txtDiet);

        txtSellerName = findViewById(R.id.txtSellerName);
        txtSellerAddress = findViewById(R.id.txtSellerAddress);
        txtCustomerCare = findViewById(R.id.txtCustomerCare);

        txtDisclaimer = findViewById(R.id.txtDisclaimer);

//        btnAddCart = findViewById(R.id.btnAddCart);

//        btnAddCart.setOnClickListener(v -> addToCart());
    }

    private void loadProductDetails() {

        String token = "Bearer " + session.getToken();

        RetrofitClass.getRetrofit().getSingleProduct(token,
                new Callback<ApiProduct>() {
                    @Override
                    public void onResponse(Call<ApiProduct> call, Response<ApiProduct> response) {

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(ProductDetailsActivity.this,
                                    "Failed to load product", Toast.LENGTH_SHORT).show();
                            finish();
                            return;
                        }

                        product = response.body();
                        bindData();
                    }

                    @Override
                    public void onFailure(Call<ApiProduct> call, Throwable t) {
                        Toast.makeText(ProductDetailsActivity.this,
                                "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        finish();
                    }
                },
                productId
        );
    }

    private void bindData() {

        // IMAGE
        Glide.with(this)
                .load(product.getImage())
                .placeholder(R.drawable.ic_launcher_background)
                .into(imgProduct);

        // BASIC
        txtTitle.setText(product.getTitle());
        txtPrice.setText("₹ " + product.getPrice());
        txtQuantity.setText(
                product.getNetQuantity() + " " + product.getUnit()
        );

        int stock = 0;
        try {
            stock = Integer.parseInt(product.getStock());
        } catch (Exception e) {
            stock = 0;
        }

        if (stock > 0) {
            txtStock.setText("In Stock");
            txtStock.setTextColor(0xFF2E7D32);
        } else {
            txtStock.setText("Out of Stock");
            txtStock.setTextColor(0xFFD32F2F);
            btnAddCart.setEnabled(false);
        }


        // DESCRIPTION
        txtDescription.setText(product.getDescription());

        // EXTRA DETAILS
        txtBrand.setText("Brand  :  " + safe(product.getBrandName()));
        txtShelfLife.setText("Shelf Life  :  " + safe(product.getShelfLife()));
        txtCountry.setText("Country  :  " + safe(product.getCountryOfOrigin()));
        txtDiet.setText("Diet  :  " + safe(product.getDietaryPreference()));

        // SELLER
//        if (product.getSeller() != null) {
//            txtSellerName.setText("Seller: " + safe(product.getSeller().getName()));
//            txtSellerAddress.setText("Address: " + safe(product.getSeller().getAddress()));
//        }

        // CUSTOMER CARE
//        if (product.getCustomerCare() != null) {
//            txtCustomerCare.setText(
//                    "Support: " +
//                            safe(product.getCustomerCare().getPhone()) +
//                            " | " +
//                            safe(product.getCustomerCare().getEmail())
//            );
//        }

        // DISCLAIMER
        txtDisclaimer.setText(product.getDisclaimer());
    }

    private void addToCart() {

        if (!session.isLoggedIn()) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }

        btnAddCart.setEnabled(false);
        btnAddCart.setText("Adding...");

        JsonObject body = new JsonObject();
        body.addProperty("userId", session.getUserId());
        body.addProperty("productId", productId);

        String token = "Bearer " + session.getToken();

        RetrofitClass.getRetrofit().addToCart(token,
                new Callback<SimpleMessageResponse>() {
                    @Override
                    public void onResponse(Call<SimpleMessageResponse> call,
                                           Response<SimpleMessageResponse> response) {

                        btnAddCart.setEnabled(true);
                        btnAddCart.setText("Add to Cart");

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(ProductDetailsActivity.this,
                                    "Add failed", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Toast.makeText(ProductDetailsActivity.this,
                                response.body().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailure(Call<SimpleMessageResponse> call, Throwable t) {
                        btnAddCart.setEnabled(true);
                        btnAddCart.setText("Add to Cart");
                        Toast.makeText(ProductDetailsActivity.this,
                                "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                body
        );
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }
}
