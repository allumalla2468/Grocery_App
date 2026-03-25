package com.example.grocery_app.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.grocery_app.R;
import com.example.grocery_app.activities.ProductsByCategoryActivity;
import com.example.grocery_app.model.ApiCategory;

import java.util.List;

public class ApiCategoryAdapter extends RecyclerView.Adapter<ApiCategoryAdapter.VH> {

    private final List<ApiCategory> list;
    private final Context context;

    public ApiCategoryAdapter(List<ApiCategory> list, Context context) {
        this.list = list;
        this.context = context;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category_api, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ApiCategory c = list.get(position);

        h.txtCategory.setText(c.getName());

        Glide.with(h.itemView.getContext())
                .load(c.getImageRes())
                .placeholder(R.drawable.ic_launcher_background)
                .into(h.imgCategory);

        h.itemView.setOnClickListener(v -> {
            Intent i = new Intent(context, ProductsByCategoryActivity.class);
            i.putExtra("category", c.getName());
            context.startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView imgCategory;
        TextView txtCategory;

        VH(@NonNull View itemView) {
            super(itemView);
            imgCategory = itemView.findViewById(R.id.imgCategory);
            txtCategory = itemView.findViewById(R.id.txtCategory);
        }
    }
}
