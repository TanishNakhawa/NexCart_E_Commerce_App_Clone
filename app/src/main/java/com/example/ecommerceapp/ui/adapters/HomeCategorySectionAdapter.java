package com.example.ecommerceapp.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ecommerceapp.R;
import com.example.ecommerceapp.models.HomeCategorySection;
import java.util.ArrayList;
import java.util.List;

public class HomeCategorySectionAdapter extends RecyclerView.Adapter<HomeCategorySectionAdapter.ViewHolder> {

    private List<HomeCategorySection> sections = new ArrayList<>();

    public void setSections(List<HomeCategorySection> sections) {
        this.sections = sections;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_home_category_section, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HomeCategorySection section = sections.get(position);
        holder.tvCategoryTitle.setText(section.getCategoryName());
        
        // Setup inner RecyclerView
        ProductAdapter productAdapter = new ProductAdapter();
        productAdapter.setProducts(section.getProducts());
        
        holder.rvCategoryProducts.setLayoutManager(new LinearLayoutManager(holder.itemView.getContext(), LinearLayoutManager.HORIZONTAL, false));
        holder.rvCategoryProducts.setAdapter(productAdapter);
        holder.rvCategoryProducts.setNestedScrollingEnabled(false);

        holder.llCategoryHeader.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(v.getContext(), com.example.ecommerceapp.ui.category.CategoryProductsActivity.class);
            intent.putExtra("CATEGORY_NAME", section.getCategoryName());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return sections.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryTitle;
        RecyclerView rvCategoryProducts;
        View llCategoryHeader;

        ViewHolder(View itemView) {
            super(itemView);
            tvCategoryTitle = itemView.findViewById(R.id.tvCategoryTitle);
            rvCategoryProducts = itemView.findViewById(R.id.rvCategoryProducts);
            llCategoryHeader = itemView.findViewById(R.id.llCategoryHeader);
        }
    }
}
