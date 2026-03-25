package com.example.grocery_app.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.grocery_app.R;
import com.example.grocery_app.activities.ProductDetailsActivity;
import com.example.grocery_app.api.RetrofitClass;
import com.example.grocery_app.model.ApiProduct;
import com.example.grocery_app.model.SimpleMessageResponse;
import com.example.grocery_app.model.WishlistToggleResponse;
import com.example.grocery_app.utils.SessionManager;
import com.google.gson.JsonObject;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ApiProductAdapter extends RecyclerView.Adapter<ApiProductAdapter.VH> {

    public interface ProductCartListener {
        void onCartChanged(); // activity will reload cart and update adapter map
    }

    private final List<ApiProduct> list;
    private final Context context;
    private final SessionManager session;
    private final ProductCartListener listener;

    // productId -> qty
    private final Map<String, Integer> cartQtyMap = new HashMap<>();

    // productId -> loading
    private final HashSet<String> loadingSet = new HashSet<>();
    private final HashSet<String> wishlistSet = new HashSet<>();
    private boolean isWishlistScreen;


    public ApiProductAdapter(
            List<ApiProduct> list,
            Context context,
            ProductCartListener listener,
            boolean isWishlistScreen
    ) {
        this.list = list;
        this.context = context;
        this.listener = listener;
        this.session = new SessionManager(context);
        this.isWishlistScreen = isWishlistScreen;
    }


    public void setCartQtyMap(Map<String, Integer> newMap) {
        cartQtyMap.clear();
        if (newMap != null) cartQtyMap.putAll(newMap);
        notifyDataSetChanged();
    }
    public void setWishlistIds(List<String> productIds) {
        wishlistSet.clear();
        wishlistSet.addAll(productIds);
        notifyDataSetChanged();
    }


    private boolean isLoading(String productId) {
        return loadingSet.contains(productId);
    }

    private void setLoading(String productId, boolean loading) {
        if (loading) loadingSet.add(productId);
        else loadingSet.remove(productId);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, @SuppressLint("RecyclerView") int position) {

        ApiProduct product = list.get(position);
        if (product == null) return;

        String productId = product.getId() == null ? "" : product.getId();

        h.txtProductName.setText(product.getTitle());
        h.txtProductPrice.setText("₹ " + product.getPrice());
        h.unit.setText(product.getUnit());
        h.netQuantity.setText(product.getNetQuantity());



        String img = product.getImage();
        Glide.with(context)
                .load(img == null ? "" : img)
                .placeholder(R.drawable.ic_launcher_background)
                .into(h.imgProduct);

        h.imgProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent i = new Intent(context, ProductDetailsActivity.class);
                i.putExtra("productId", product.getId());
                context.startActivity(i);


            }
        });

        boolean inWishlist = wishlistSet.contains(productId);

        h.imgWishlist.setImageResource(
                inWishlist ? R.drawable.outline_bookmark_heart_24
                        : R.drawable.baseline_bookmark_border_24
        );


        int qty = cartQtyMap.containsKey(productId) ? cartQtyMap.get(productId) : 0;
        boolean loading = isLoading(productId);

        // show/hide loader
        h.progressCart.setVisibility(loading ? View.VISIBLE : View.GONE);

        // disable clicks while loading
        h.btnAddCart.setEnabled(!loading);
        h.btnPlus.setEnabled(!loading);
        h.btnMinus.setEnabled(!loading);

        float alpha = loading ? 0.5f : 1f;
        h.btnAddCart.setAlpha(alpha);
        h.btnPlus.setAlpha(alpha);
        h.btnMinus.setAlpha(alpha);

        // UI: ADD or Qty Layout
        if (qty > 0) {
            h.btnAddCart.setVisibility(View.GONE);
            h.layoutQty.setVisibility(View.VISIBLE);
            h.txtQty.setText(String.valueOf(qty));
            h.btnMinus.setAlpha((qty == 1 ? 0.4f : 1f) * alpha);
        } else {
            h.btnAddCart.setVisibility(View.VISIBLE);
            h.layoutQty.setVisibility(View.GONE);
        }

        // ADD
        h.btnAddCart.setOnClickListener(v -> {
            if (!session.isLoggedIn()) {
                Toast.makeText(context, "Please login first", Toast.LENGTH_SHORT).show();
                return;
            }
            if (productId.isEmpty()) return;

            setLoading(productId, true);

            JsonObject body = new JsonObject();
            body.addProperty("userId", session.getUserId());
            body.addProperty("productId", productId);

            String token = "Bearer " + session.getToken();

            RetrofitClass.getRetrofit().addToCart(token, new Callback<SimpleMessageResponse>() {
                @Override
                public void onResponse(Call<SimpleMessageResponse> call, Response<SimpleMessageResponse> response) {
                    setLoading(productId, false);

                    if (!response.isSuccessful() || response.body() == null) {
                        Toast.makeText(context, "Add failed: " + response.code(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Toast.makeText(context, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    if (listener != null) listener.onCartChanged();
                }

                @Override
                public void onFailure(Call<SimpleMessageResponse> call, Throwable t) {
                    setLoading(productId, false);
                    Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }, body);
        });

        // PLUS
        h.btnPlus.setOnClickListener(v -> {
            int current = cartQtyMap.containsKey(productId) ? cartQtyMap.get(productId) : 0;
            if (current <= 0 || productId.isEmpty()) return;
            updateQty(productId, current + 1);
        });

        // MINUS
        h.btnMinus.setOnClickListener(v -> {
            int current = cartQtyMap.containsKey(productId) ? cartQtyMap.get(productId) : 0;
            if (current <= 0 || productId.isEmpty()) return;

            if (current > 1) updateQty(productId, current - 1);
            else removeItem(productId);
        });

        h.imgWishlist.setOnClickListener(v -> {

            JsonObject body = new JsonObject();
            body.addProperty("userId", session.getUserId());
            body.addProperty("productId", productId);

            String token = "Bearer " + session.getToken();

            RetrofitClass.getRetrofit().toggleWishlist(
                    token,
                    new Callback<WishlistToggleResponse>() {
                        @Override
                        public void onResponse(Call<WishlistToggleResponse> call,
                                               Response<WishlistToggleResponse> response) {

                            if (!response.isSuccessful() || response.body() == null) return;

                            if (isWishlistScreen) {

                                int pos = h.getAdapterPosition();

                                if (pos != RecyclerView.NO_POSITION) {
                                    list.remove(pos);
                                    notifyItemRemoved(pos);
                                }

                            } else {
                                if (response.body().isInWishlist()) {
                                    wishlistSet.add(productId);
                                } else {
                                    wishlistSet.remove(productId);
                                }
                                notifyItemChanged(position);
                            }

                        }

                        @Override
                        public void onFailure(Call<WishlistToggleResponse> call, Throwable t) {
                            Toast.makeText(context, "Error", Toast.LENGTH_SHORT).show();
                        }
                    },
                    body
            );
        });

    }

    private void updateQty(String productId, int qty) {

        if (!session.isLoggedIn()) return;

        setLoading(productId, true);

        JsonObject body = new JsonObject();
        body.addProperty("userId", session.getUserId());
        body.addProperty("productId", productId);
        body.addProperty("quantity", String.valueOf(qty)); // your api expects string

        String token = "Bearer " + session.getToken();

        RetrofitClass.getRetrofit().updateCartQty(token, new Callback<SimpleMessageResponse>() {
            @Override
            public void onResponse(Call<SimpleMessageResponse> call, Response<SimpleMessageResponse> response) {
                setLoading(productId, false);

                if (!response.isSuccessful()) {
                    Toast.makeText(context, "Update failed: " + response.code(), Toast.LENGTH_SHORT).show();
                    return;
                }
                if (listener != null) listener.onCartChanged();
            }

            @Override
            public void onFailure(Call<SimpleMessageResponse> call, Throwable t) {
                setLoading(productId, false);
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }, body);
    }

    private void removeItem(String productId) {

        if (!session.isLoggedIn()) return;

        setLoading(productId, true);

        JsonObject body = new JsonObject();
        body.addProperty("userId", session.getUserId());
        body.addProperty("productId", productId);

        String token = "Bearer " + session.getToken();

        RetrofitClass.getRetrofit().removeCartItem(token, new Callback<SimpleMessageResponse>() {
            @Override
            public void onResponse(Call<SimpleMessageResponse> call, Response<SimpleMessageResponse> response) {
                setLoading(productId, false);

                if (!response.isSuccessful()) {
                    Toast.makeText(context, "Remove failed: " + response.code(), Toast.LENGTH_SHORT).show();
                    return;
                }
                if (listener != null) listener.onCartChanged();
            }

            @Override
            public void onFailure(Call<SimpleMessageResponse> call, Throwable t) {
                setLoading(productId, false);
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }, body);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {

        ImageView imgProduct,imgWishlist;
        TextView txtProductName, txtProductPrice, txtQty, stock, netQuantity, unit;
        TextView btnPlus, btnMinus;
        Button btnAddCart;
        LinearLayout layoutQty;
        ProgressBar progressCart;

        VH(@NonNull View v) {
            super(v);

            imgProduct = v.findViewById(R.id.imgProduct);
            imgWishlist = v.findViewById(R.id.imgWishlist);

            txtProductName = v.findViewById(R.id.txtProductName);
            txtProductPrice = v.findViewById(R.id.txtProductPrice);

            unit = v.findViewById(R.id.unit);
            netQuantity = v.findViewById(R.id.netQuantity);

            txtQty = v.findViewById(R.id.txtQty);
            btnPlus = v.findViewById(R.id.btnPlus);
            btnMinus = v.findViewById(R.id.btnMinus);
            btnAddCart = v.findViewById(R.id.btnAddCart);
            layoutQty = v.findViewById(R.id.layoutQty);

            progressCart = v.findViewById(R.id.progressCart);
        }
    }
}
