package com.example.ecommerceapp.ui.search;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.ecommerceapp.databinding.ActivitySearchBinding;
import com.example.ecommerceapp.ui.adapters.CategoryAdapter;
import com.example.ecommerceapp.ui.adapters.ProductAdapter;

public class SearchActivity extends AppCompatActivity {

    private ActivitySearchBinding binding;
    private SearchViewModel viewModel;
    private ProductAdapter adapter;
    private CategoryAdapter categoryAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);
        
        setSupportActionBar(binding.toolbarSearch);
        binding.toolbarSearch.setNavigationOnClickListener(v -> onBackPressed());

        adapter = new ProductAdapter();
        binding.rvSearchResults.setAdapter(adapter);

        categoryAdapter = new CategoryAdapter();
        binding.rvSearchCategories.setAdapter(categoryAdapter);

        viewModel.getAllCategories().observe(this, categories -> {
            if (categories != null) {
                categoryAdapter.setCategories(categories);
            }
        });

        binding.etSearchQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s != null && s.length() > 0) {
                    binding.rvSearchCategories.setVisibility(View.GONE);
                    binding.tvCategoriesTitle.setVisibility(View.GONE);
                    performSearch(s.toString());
                } else {
                    adapter.setProducts(new java.util.ArrayList<>());
                    binding.tvNoResults.setVisibility(View.GONE);
                    binding.rvSearchResults.setVisibility(View.GONE);
                    binding.rvSearchCategories.setVisibility(View.VISIBLE);
                    binding.tvCategoriesTitle.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        // Auto-focus keyboard
        binding.etSearchQuery.requestFocus();
    }

    private void performSearch(String query) {
        viewModel.searchProducts(query).observe(this, products -> {
            if (products != null && !products.isEmpty()) {
                adapter.setProducts(products);
                binding.tvNoResults.setVisibility(View.GONE);
                binding.rvSearchResults.setVisibility(View.VISIBLE);
            } else {
                adapter.setProducts(null);
                binding.tvNoResults.setVisibility(View.VISIBLE);
                binding.rvSearchResults.setVisibility(View.GONE);
            }
        });
    }
}
