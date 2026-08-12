package com.example.ecommerceapp.ui.category;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.ecommerceapp.models.Product;
import com.example.ecommerceapp.repository.HomeRepository;
import java.util.List;

import com.example.ecommerceapp.repository.CartRepository;
import com.example.ecommerceapp.models.CartItem;

public class CategoryProductsViewModel extends AndroidViewModel {
    private final HomeRepository repository;
    private final CartRepository cartRepository;

    public CategoryProductsViewModel(@NonNull Application application) {
        super(application);
        repository = new HomeRepository(application);
        cartRepository = new CartRepository(application);
    }

    public LiveData<List<Product>> getProductsByCategory(int categoryId) {
        return repository.getProductsByCategory(categoryId);
    }

    public LiveData<List<Product>> getProductsByCategoryName(String categoryName) {
        return repository.getProductsByCategoryName(categoryName);
    }

    public void addToCart(Product product) {
        CartItem cartItem = new CartItem();
        cartItem.setProductId(product.getId());
        cartItem.setProductName(product.getName());
        cartItem.setProductImageUrl(product.getImageUrl());
        cartItem.setPrice(product.getPrice());
        cartItem.setQuantity(1);
        cartRepository.addToCart(cartItem);
    }
}
