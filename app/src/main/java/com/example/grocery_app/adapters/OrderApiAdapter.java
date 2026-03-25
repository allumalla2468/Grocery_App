package com.example.grocery_app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.grocery_app.R;
import com.example.grocery_app.model.ApiOrder;

import org.jspecify.annotations.NonNull;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderApiAdapter extends RecyclerView.Adapter<OrderApiAdapter.VH> {

    List<ApiOrder> list;

    public OrderApiAdapter(List<ApiOrder> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        ApiOrder o = list.get(i);

        // Date
        h.txtDate.setText(formatApiDate(o.getCreatedAt()));

        // Amount
        h.txtAmount.setText("₹ " + o.getTotalAmount());

        // Items count
        int itemCount = (o.getItems() != null) ? o.getItems().size() : 0;

        h.txtExtra.setText(itemCount + " Items • " + o.getPaymentMethod());

        // Status
        String status = o.getStatus() == null ? "" : o.getStatus().toUpperCase();

        if (status.contains("DELIVER")) {
            h.txtStatus.setText("DELIVERED");
            h.txtStatus.setTextColor(0xFF2E7D32);
        } else {
            h.txtStatus.setText("PENDING");
            h.txtStatus.setTextColor(0xFFF57C00);
        }

        // Optional OrderId show if your item_order has txtOrderId visible
//        if (h.txtOrderId != null) {
//            h.txtOrderId.setText("Order #" + o.getItems());
//        }
    }

    private String formatApiDate(String createdAt) {
        try {
            // Example: 2026-01-22T06:20:24.048Z
            SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
            input.setLenient(true);
            Date d = input.parse(createdAt);

            SimpleDateFormat output = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
            return d == null ? createdAt : output.format(d);
        } catch (Exception e) {
            return createdAt;
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtOrderId, txtStatus, txtDate, txtAmount, txtExtra;

        VH(View v) {
            super(v);
            txtOrderId = v.findViewById(R.id.txtOrderId);
            txtStatus = v.findViewById(R.id.txtStatus);
            txtDate = v.findViewById(R.id.txtDate);
            txtAmount = v.findViewById(R.id.txtAmount);
            txtExtra = v.findViewById(R.id.txtExtra);
        }
    }
}
