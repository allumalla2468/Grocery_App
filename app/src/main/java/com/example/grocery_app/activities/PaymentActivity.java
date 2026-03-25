package com.example.grocery_app.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.example.grocery_app.R;
import com.example.grocery_app.api.RetrofitClass;
import com.example.grocery_app.model.CartResponse;
import com.example.grocery_app.model.CartItem;
import com.example.grocery_app.model.SimpleMessageResponse;
import com.example.grocery_app.utils.SessionManager;
import com.google.gson.JsonObject;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentActivity extends AppCompatActivity {

    RadioGroup radioPayment;
    SessionManager session;

    // ✅ These should be passed from AddressActivity
    // We will pass full address values in intent (recommended)
    String fullName, phone, adressLine, city, state, pincode;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_payment);

        session = new SessionManager(this);
        radioPayment = findViewById(R.id.radioPayment);

        // ✅ get address details from intent (send from AddressActivity)
        fullName = getIntent().getStringExtra("fullName");
        phone = getIntent().getStringExtra("phone");
        adressLine = getIntent().getStringExtra("adressLine");
        city = getIntent().getStringExtra("city");
        state = getIntent().getStringExtra("state");
        pincode = getIntent().getStringExtra("pincode");

        findViewById(R.id.btnPayNow).setOnClickListener(v -> {

            int selectedId = radioPayment.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton selectedButton = findViewById(selectedId);
            String paymentMode = selectedButton.getText().toString().toLowerCase();
            // example: "Online" -> "online"

            // ✅ call API
            placeOrderApi(paymentMode);
        });
    }

    private void placeOrderApi(String paymentMethod) {

        String userId = session.getUserId();
        String token = "Bearer " + session.getToken();

        if (userId == null || userId.isEmpty()) {
            Toast.makeText(this, "UserId missing. Login again.", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Address must exist
        if (fullName == null || fullName.isEmpty()) {
            Toast.makeText(this, "Address not selected", Toast.LENGTH_SHORT).show();
            return;
        }

        // ✅ Optional: check cart empty using cart API
        RetrofitClass.getRetrofit().getCart(token, new Callback<CartResponse>() {
            @Override
            public void onResponse(Call<CartResponse> call, Response<CartResponse> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(PaymentActivity.this, "Cart load failed: " + response.code(), Toast.LENGTH_SHORT).show();
                    return;
                }

                List<CartItem> items = response.body().getItems();
                if (items == null || items.isEmpty()) {
                    Toast.makeText(PaymentActivity.this, "Cart is empty", Toast.LENGTH_SHORT).show();
                    return;
                }

                // ✅ Build place-order payload
                JsonObject body = new JsonObject();
                body.addProperty("userId", userId);

                JsonObject addressObj = new JsonObject();
                addressObj.addProperty("fullName", fullName);
                addressObj.addProperty("phone", phone);
                addressObj.addProperty("adressLine", adressLine);
                addressObj.addProperty("city", city);
                addressObj.addProperty("state", state);
                addressObj.addProperty("pincode", pincode);

                body.add("address", addressObj);
                body.addProperty("paymentMethod", paymentMethod);

                // ✅ Place order
                RetrofitClass.getRetrofit().placeOrder(token, new Callback<SimpleMessageResponse>() {
                    @Override
                    public void onResponse(Call<SimpleMessageResponse> call, Response<SimpleMessageResponse> response) {

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(PaymentActivity.this, "Order failed: " + response.code(), Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Toast.makeText(PaymentActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(PaymentActivity.this, PaymentSuccessActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onFailure(Call<SimpleMessageResponse> call, Throwable t) {
                        Toast.makeText(PaymentActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }, body);
            }

            @Override
            public void onFailure(Call<CartResponse> call, Throwable t) {
                Toast.makeText(PaymentActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }, userId);
    }
}
