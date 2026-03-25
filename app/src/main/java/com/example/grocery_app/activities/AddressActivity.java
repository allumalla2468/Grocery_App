package com.example.grocery_app.activities;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.grocery_app.R;
import com.example.grocery_app.activities.PaymentActivity;
import com.example.grocery_app.adapters.AddressAdapter;
import com.example.grocery_app.api.RetrofitClass;
import com.example.grocery_app.model.ApiAddress;
import com.example.grocery_app.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddressActivity extends AppCompatActivity {

    RecyclerView recyclerAddress;
    Button btnContinue, btnSave, btnCancel;
//    LinearLayout layoutAddressList, layoutAddAddress;
//    EditText etName, etPhone, etAddress, etCity, etPincode, etState;
    TextView btnAddAddress;

    SessionManager session;

    List<ApiAddress> addressList = new ArrayList<>();
    AddressAdapter adapter;

    int selectedIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_address);

        recyclerAddress = findViewById(R.id.recyclerAddress);
        btnAddAddress = findViewById(R.id.btnAddAddress);
        btnContinue = findViewById(R.id.btnContinue);

        session = new SessionManager(this);

        recyclerAddress.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AddressAdapter(addressList, position -> {
            selectedIndex = position;
        });
        recyclerAddress.setAdapter(adapter);

        loadAddressesFromApi();

        btnContinue.setOnClickListener(v -> {

            if (selectedIndex == -1) {
                Toast.makeText(this, "Select address", Toast.LENGTH_SHORT).show();
                return;
            }

            ApiAddress a = addressList.get(selectedIndex);

            Intent intent = new Intent(this, PaymentActivity.class);
            intent.putExtra("addressId", a.getId());
            intent.putExtra("fullName", a.getFullName());
            intent.putExtra("phone", a.getPhone());
            intent.putExtra("adressLine", a.getAdressLine());
            intent.putExtra("city", a.getCity());
            intent.putExtra("state", a.getState());
            intent.putExtra("pincode", a.getPincode());
            startActivity(intent);
        });
    }

    private void loadAddressesFromApi() {

        String token = "Bearer " + session.getToken();
        String userId = session.getUserId();

        RetrofitClass.getRetrofit().getUserAddresses(token,
                new Callback<List<ApiAddress>>() {
                    @Override
                    public void onResponse(Call<List<ApiAddress>> call,
                                           Response<List<ApiAddress>> response) {

                        if (!response.isSuccessful() || response.body() == null)
                            return;

                        addressList.clear();
                        addressList.addAll(response.body());
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onFailure(Call<List<ApiAddress>> call, Throwable t) {
                        Toast.makeText(AddressActivity.this,
                                "Error", Toast.LENGTH_SHORT).show();
                    }
                }, userId);
    }
}
