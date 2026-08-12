package com.example.ecommerceapp.ui.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.ecommerceapp.R;
import com.example.ecommerceapp.models.Product;
import com.example.ecommerceapp.ui.product.ProductDetailsActivity;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductListAdapter extends RecyclerView.Adapter<ProductListAdapter.ProductListViewHolder> {

    public interface OnAddToCartClickListener {
        void onAddToCartClick(Product product);
    }

    private List<Product> products = new ArrayList<>();
    private OnAddToCartClickListener onAddToCartClickListener;

    public void setOnAddToCartClickListener(OnAddToCartClickListener listener) {
        this.onAddToCartClickListener = listener;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_list, parent, false);
        return new ProductListViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductListViewHolder holder, int position) {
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
        
        // Mock rating count for UI
        holder.tvRating.setText(String.format(Locale.US, "%.1f ★ (120)", product.getRating()));

        Glide.with(holder.itemView.getContext())
                .load(product.getImageUrl())
                .into(holder.ivProduct);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ProductDetailsActivity.class);
            intent.putExtra("PRODUCT_FIRESTORE_ID", product.getFirestoreId());
            intent.putExtra("PRODUCT_ID", product.getId());
            intent.putExtra("PRODUCT_NAME", product.getName());
            intent.putExtra("PRODUCT_PRICE", product.getPrice());
            intent.putExtra("PRODUCT_IMAGE", product.getImageUrl());
            v.getContext().startActivity(intent);
        });
        
        holder.btnAddToCart.setOnClickListener(v -> {
            if (onAddToCartClickListener != null) {
                onAddToCartClickListener.onAddToCartClick(product);
            }
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    class ProductListViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvName, tvPrice, tvDiscount, tvRating;
        Button btnAddToCart;
        
        public ProductListViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivProduct);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvDiscount = itemView.findViewById(R.id.tvDiscount);
            tvRating = itemView.findViewById(R.id.tvRating);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}
