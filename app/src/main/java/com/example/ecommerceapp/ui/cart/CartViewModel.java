package com.example.ecommerceapp.ui.cart;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.ecommerceapp.models.CartItem;
import com.example.ecommerceapp.repository.CartRepository;
import java.util.List;

public class CartViewModel extends AndroidViewModel {
    private final CartRepository repository;
    private final LiveData<List<CartItem>> allCartItems;
    private final MutableLiveData<Double> subtotal = new MutableLiveData<>(0.0);

    public CartViewModel(@NonNull Application application) {
        super(application);
        repository = new CartRepository(application);
        allCartItems = repository.getAllCartItems();
    }

    public LiveData<List<CartItem>> getAllCartItems() {
        return allCartItems;
    }

    public LiveData<Double> getSubtotal() {
        return subtotal;
    }

    public void calculateSubtotal(List<CartItem> items) {
        double total = 0;
        if (items != null) {
            for (CartItem item : items) {
                total += (item.getPrice() * item.getQuantity());
            }
        }
        subtotal.setValue(total);
    }

    public void increaseQuantity(CartItem item) {
        repository.updateQuantity(item, item.getQuantity() + 1);
    }

    public void decreaseQuantity(CartItem item) {
        repository.updateQuantity(item, item.getQuantity() - 1);
    }
}
