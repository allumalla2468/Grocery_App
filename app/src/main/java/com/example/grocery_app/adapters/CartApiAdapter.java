package com.example.grocery_app.adapters;

import android.content.Context;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.grocery_app.R;
import com.example.grocery_app.api.RetrofitClass;
import com.example.grocery_app.model.CartItem;
import com.example.grocery_app.model.SimpleMessageResponse;
import com.example.grocery_app.utils.SessionManager;
import com.google.gson.JsonObject;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartApiAdapter extends RecyclerView.Adapter<CartApiAdapter.VH> {

    public interface CartListener {
        void onCartChanged();
    }

    private final List<CartItem> list;
    private final Context context;
    private final CartListener listener;
    private final SessionManager session;

    public CartApiAdapter(List<CartItem> list, Context context, CartListener listener) {
        this.list = list;
        this.context = context;
        this.listener = listener;
        this.session = new SessionManager(context);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {

        CartItem item = list.get(position);

        if (item.getProduct() == null) return;

        String productId = item.getProduct().getId();

        h.txtName.setText(item.getProduct().getTitle());
        h.txtQty.setText(String.valueOf(item.getQuantity()));
        h.unit.setText(item.getProduct().getUnit());
        h.netQuantity.setText(item.getProduct().getNetQuantity());
        h.txtPrice.setText("₹" + (item.getQuantity() * item.getProduct().getPrice()));

        Glide.with(context)
                .load(item.getProduct().getImage())
                .placeholder(R.drawable.fruits1)
                .into(h.imgProduct);





        // ➕ PLUS
        h.btnPlus.setOnClickListener(v -> {
            showLoading(h);
            updateQty(productId, item.getQuantity() + 1, h);
        });

        // ➖ MINUS (min 1)
        h.btnMinus.setOnClickListener(v -> {
            showLoading(h);

            if (item.getQuantity() > 1) {
                updateQty(productId, item.getQuantity() - 1, h);
            } else {
                // ✅ qty == 1 → remove item
                removeItem(productId, h);
            }
        });

        h.btnDeleteIcon.setOnClickListener(v -> {
            showLoading(h);
            removeItem(productId, h);
        });



        // ❌ REMOVE
        h.btnRemove.setOnClickListener(v -> {
            showLoading(h);
            removeItem(productId, h);
        });
    }

    private void updateQty(String productId, int qty, VH holder) {

        JsonObject body = new JsonObject();
        body.addProperty("userId", session.getUserId());
        body.addProperty("productId", productId);
        body.addProperty("quantity", String.valueOf(qty));

        String token = "Bearer " + session.getToken();

        RetrofitClass.getRetrofit().updateCartQty(token, new Callback<SimpleMessageResponse>() {

            @Override
            public void onResponse(Call<SimpleMessageResponse> call,
                                   Response<SimpleMessageResponse> response) {

                hideLoading(holder);

                if (!response.isSuccessful()) {
                    Toast.makeText(context, "Update failed", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (listener != null) listener.onCartChanged();
            }

            @Override
            public void onFailure(Call<SimpleMessageResponse> call, Throwable t) {
                hideLoading(holder);
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }, body);
    }


    private void showLoading(VH h) {
        h.layoutQtyControls.setVisibility(View.INVISIBLE);
        h.progressQty.setVisibility(View.VISIBLE);
    }

    private void hideLoading(VH h) {
        h.progressQty.setVisibility(View.GONE);
        h.layoutQtyControls.setVisibility(View.VISIBLE);
    }



    private void removeItem(String productId, VH holder) {

        JsonObject body = new JsonObject();
        body.addProperty("userId", session.getUserId());
        body.addProperty("productId", productId);

        String token = "Bearer " + session.getToken();

        RetrofitClass.getRetrofit().removeCartItem(token, new Callback<SimpleMessageResponse>() {

            @Override
            public void onResponse(Call<SimpleMessageResponse> call,
                                   Response<SimpleMessageResponse> response) {

                hideLoading(holder);

                if (!response.isSuccessful()) {
                    Toast.makeText(context, "Remove failed", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (listener != null) listener.onCartChanged();
            }

            @Override
            public void onFailure(Call<SimpleMessageResponse> call, Throwable t) {
                hideLoading(holder);
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }, body);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {

        ImageView imgProduct;
        TextView txtName, txtQty, txtPrice,unit,netQuantity;
        TextView btnPlus, btnMinus, btnRemove;
        View layoutQtyControls;
        ProgressBar progressQty;
        ImageView btnDeleteIcon;


        VH(@NonNull View v) {
            super(v);

            imgProduct = v.findViewById(R.id.imgProduct);
            txtName = v.findViewById(R.id.txtName);
            txtQty = v.findViewById(R.id.txtQty);
            txtPrice = v.findViewById(R.id.txtPrice);

            unit = v.findViewById(R.id.unit);
            netQuantity = v.findViewById(R.id.netQuantity);

            btnPlus = v.findViewById(R.id.btnPlus);
            btnMinus = v.findViewById(R.id.btnMinus);
            btnRemove = v.findViewById(R.id.btnRemove);

            layoutQtyControls = v.findViewById(R.id.layoutQtyControls);
            progressQty = v.findViewById(R.id.progressQty);
            btnDeleteIcon = v.findViewById(R.id.btnDeleteIcon);

        }
    }

}
