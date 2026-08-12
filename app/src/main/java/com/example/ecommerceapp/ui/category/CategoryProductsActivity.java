package com.example.ecommerceapp.ui.category;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.ecommerceapp.databinding.ActivityCategoryProductsBinding;
import com.example.ecommerceapp.ui.adapters.ProductListAdapter;

public class CategoryProductsActivity extends AppCompatActivity {

    private ActivityCategoryProductsBinding binding;
    private CategoryProductsViewModel viewModel;
    private ProductListAdapter productAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategoryProductsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(CategoryProductsViewModel.class);

        int categoryId = getIntent().getIntExtra("CATEGORY_ID", -1);
        String categoryName = getIntent().getStringExtra("CATEGORY_NAME");

        setSupportActionBar(binding.toolbarCategoryProducts);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            if (categoryName != null) {
                getSupportActionBar().setTitle(categoryName);
            }
        }
        binding.toolbarCategoryProducts.setNavigationOnClickListener(v -> onBackPressed());

        productAdapter = new ProductListAdapter();
        productAdapter.setOnAddToCartClickListener(product -> {
            viewModel.addToCart(product);
            android.widget.Toast.makeText(this, "Added " + product.getName() + " to Cart", android.widget.Toast.LENGTH_SHORT).show();
        });
        binding.rvCategoryProducts.setAdapter(productAdapter);

        if (categoryName != null && !categoryName.isEmpty()) {
            viewModel.getProductsByCategoryName(categoryName).observe(this, products -> {
                if (products != null) {
                    productAdapter.setProducts(products);
                }
            });
        } else if (categoryId != -1) {
            viewModel.getProductsByCategory(categoryId).observe(this, products -> {
                if (products != null) {
                    productAdapter.setProducts(products);
                }
            });
        }
    }
}
