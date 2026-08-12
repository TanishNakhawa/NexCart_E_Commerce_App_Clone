package com.example.ecommerceapp.ui.product;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.ecommerceapp.models.Product;
import com.example.ecommerceapp.repository.HomeRepository;

import com.example.ecommerceapp.repository.CartRepository;
import com.example.ecommerceapp.models.CartItem;

public class ProductDetailsViewModel extends AndroidViewModel {
    private final HomeRepository repository;
    private final CartRepository cartRepository;

    public ProductDetailsViewModel(@NonNull Application application) {
        super(application);
        repository = new HomeRepository(application);
        cartRepository = new CartRepository(application);
    }

    public LiveData<Product> getProductById(int productId) {
        return repository.getProductById(productId);
    }

    public void addToCart(Product product, double finalPrice, double originalPrice, double discountPercentage) {
        CartItem cartItem = new CartItem();
        cartItem.setProductId(product.getId());
        cartItem.setProductName(product.getName());
        cartItem.setProductImageUrl(product.getImageUrl());
        cartItem.setPrice(finalPrice);
        cartItem.setOriginalPrice(originalPrice);
        cartItem.setDiscountPercentage(discountPercentage);
        cartItem.setQuantity(1);
        cartRepository.addToCart(cartItem);
    }
}
