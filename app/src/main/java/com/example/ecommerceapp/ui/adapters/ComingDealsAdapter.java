package com.example.ecommerceapp.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ecommerceapp.R;
import java.util.List;

public class ComingDealsAdapter extends RecyclerView.Adapter<ComingDealsAdapter.DealViewHolder> {

    private final List<Integer> imageResIds;

    public ComingDealsAdapter(List<Integer> imageResIds) {
        this.imageResIds = imageResIds;
    }

    @NonNull
    @Override
    public DealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_coming_deal, parent, false);
        return new DealViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DealViewHolder holder, int position) {
        int imageResId = imageResIds.get(position);
        holder.ivDealImage.setImageResource(imageResId);
        
        holder.itemView.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(v.getContext(), com.example.ecommerceapp.ui.home.FullScreenImageActivity.class);
            intent.putExtra(com.example.ecommerceapp.ui.home.FullScreenImageActivity.EXTRA_IMAGE_RES_ID, imageResId);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return imageResIds != null ? imageResIds.size() : 0;
    }

    static class DealViewHolder extends RecyclerView.ViewHolder {
        ImageView ivDealImage;
        public DealViewHolder(@NonNull View itemView) {
            super(itemView);
            ivDealImage = itemView.findViewById(R.id.ivDealImage);
        }
    }
}
