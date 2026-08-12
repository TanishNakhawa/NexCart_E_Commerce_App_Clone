package com.example.ecommerceapp.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.ecommerceapp.R;
import com.example.ecommerceapp.models.Product;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> products = new ArrayList<>();

    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);
        double originalPrice = product.getPrice();
        double discountPercentage = product.getDiscount();
        double finalPrice = originalPrice - ((originalPrice * discountPercentage) / 100.0);

        holder.tvName.setText(product.getName());
        holder.tvPrice.setText(String.format(Locale.US, "₹%.2f", finalPrice));
        
        if (discountPercentage > 0) {
            holder.tvDiscount.setText(String.format(Locale.US, "-%.0f%%", discountPercentage));
            holder.tvDiscount.setVisibility(View.VISIBLE);
        } else {
            holder.tvDiscount.setVisibility(View.GONE);
        }
        
        holder.tvRating.setText(String.format(Locale.US, "%.1f ★", product.getRating()));

        Glide.with(holder.itemView.getContext())
                .load(product.getImageUrl())
                .into(holder.ivProduct);

        holder.itemView.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(v.getContext(), com.example.ecommerceapp.ui.product.ProductDetailsActivity.class);
            intent.putExtra("PRODUCT_FIRESTORE_ID", product.getFirestoreId());
            // Keep basic fields for fallback/loading
            intent.putExtra("PRODUCT_ID", product.getId());
            intent.putExtra("PRODUCT_NAME", product.getName());
            intent.putExtra("PRODUCT_PRICE", originalPrice);
            intent.putExtra("PRODUCT_IMAGE", product.getImageUrl());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvName, tvPrice, tvDiscount, tvRating;
        
        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivProduct);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvDiscount = itemView.findViewById(R.id.tvDiscount);
            tvRating = itemView.findViewById(R.id.tvRating);
        }
    }
}
