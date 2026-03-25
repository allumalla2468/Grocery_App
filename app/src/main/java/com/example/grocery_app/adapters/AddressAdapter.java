package com.example.grocery_app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.grocery_app.R;
import com.example.grocery_app.model.ApiAddress;

import java.util.List;

public class AddressAdapter extends RecyclerView.Adapter<AddressAdapter.VH> {

    public interface OnSelect {
        void onSelect(int position);
    }

    private List<ApiAddress> list;
    private OnSelect listener;
    private int selectedPos = -1;

    public AddressAdapter(List<ApiAddress> list, OnSelect listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_address_radio, parent, false);
        return new VH(v);
    }



    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {

        ApiAddress a = list.get(position);

        h.txtName.setText(a.getFullName());
        h.txtAddress.setText(
                a.getAdressLine() + ", " +
                        a.getCity() + ", " +
                        a.getState() + " - " +
                        a.getPincode());

        h.txtPhone.setText(a.getPhone());

        h.radio.setChecked(position == selectedPos);

        h.itemView.setOnClickListener(v -> {
            selectedPos = position;
            listener.onSelect(position);
            notifyDataSetChanged();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {

        TextView txtName, txtAddress, txtPhone;
        RadioButton radio;

        VH(View v) {
            super(v);
            txtName = v.findViewById(R.id.txtName);
            txtAddress = v.findViewById(R.id.txtAddress);
            txtPhone = v.findViewById(R.id.txtPhone);
            radio = v.findViewById(R.id.radioSelect);
        }
    }
}
