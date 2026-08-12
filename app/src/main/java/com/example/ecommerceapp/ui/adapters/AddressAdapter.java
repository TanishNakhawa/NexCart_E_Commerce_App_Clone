package com.example.ecommerceapp.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ecommerceapp.R;
import com.example.ecommerceapp.models.Address;
import java.util.ArrayList;
import java.util.List;

public class AddressAdapter extends RecyclerView.Adapter<AddressAdapter.AddressViewHolder> {

    private List<Address> addresses = new ArrayList<>();
    private OnAddressSelectedListener listener;
    private OnAddressEditListener editListener;

    public interface OnAddressSelectedListener {
        void onAddressSelected(Address address);
    }
    
    public interface OnAddressEditListener {
        void onAddressEdit(Address address);
    }

    public AddressAdapter(OnAddressSelectedListener listener, OnAddressEditListener editListener) {
        this.listener = listener;
        this.editListener = editListener;
    }

    public void setAddresses(List<Address> addresses) {
        this.addresses = addresses;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AddressViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_address, parent, false);
        return new AddressViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AddressViewHolder holder, int position) {
        Address address = addresses.get(position);
        
        holder.tvName.setText(address.getFullName());
        holder.tvMobile.setText(address.getMobileNumber());
        
        StringBuilder addressText = new StringBuilder();
        if (address.getFlatHouse() != null && !address.getFlatHouse().isEmpty()) {
            addressText.append(address.getFlatHouse()).append("\n");
        }
        if (address.getAreaStreet() != null && !address.getAreaStreet().isEmpty()) {
            addressText.append(address.getAreaStreet()).append("\n");
        }
        if (address.getLandmark() != null && !address.getLandmark().isEmpty()) {
            addressText.append("Landmark: ").append(address.getLandmark()).append("\n");
        }
        addressText.append(address.getTownCity()).append(", ").append(address.getState())
                .append(" - ").append(address.getPincode());
                
        holder.tvAddressLines.setText(addressText.toString());

        if (address.isDefault()) {
            holder.tvDefaultBadge.setVisibility(View.VISIBLE);
            holder.rbDefault.setChecked(true);
        } else {
            holder.tvDefaultBadge.setVisibility(View.GONE);
            holder.rbDefault.setChecked(false);
        }
        
        holder.rbDefault.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAddressSelected(address);
            }
        });
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAddressSelected(address);
            }
        });
        
        holder.btnEdit.setOnClickListener(v -> {
            if (editListener != null) {
                editListener.onAddressEdit(address);
            }
        });
    }

    @Override
    public int getItemCount() {
        return addresses != null ? addresses.size() : 0;
    }

    static class AddressViewHolder extends RecyclerView.ViewHolder {
        TextView tvDefaultBadge, tvName, tvMobile, tvAddressLines;
        RadioButton rbDefault;
        android.widget.Button btnEdit;

        public AddressViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDefaultBadge = itemView.findViewById(R.id.tvDefaultBadge);
            tvName = itemView.findViewById(R.id.tvName);
            tvMobile = itemView.findViewById(R.id.tvMobile);
            tvAddressLines = itemView.findViewById(R.id.tvAddressLines);
            rbDefault = itemView.findViewById(R.id.rbDefault);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }
}
