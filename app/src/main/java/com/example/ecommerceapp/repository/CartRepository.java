package com.example.ecommerceapp.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.ecommerceapp.db.AppDatabase;
import com.example.ecommerceapp.db.CartDao;
import com.example.ecommerceapp.models.CartItem;
import java.util.List;
import java.util.concurrent.ExecutorService;

public class CartRepository {
    private final CartDao cartDao;
    private final ExecutorService executorService;
    private final LiveData<List<CartItem>> allCartItems;

    public CartRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        cartDao = db.cartDao();
        executorService = AppDatabase.databaseWriteExecutor;
        allCartItems = cartDao.getAllCartItems();
    }

    public LiveData<List<CartItem>> getAllCartItems() {
        return allCartItems;
    }

    public void addToCart(CartItem item) {
        executorService.execute(() -> {
            CartItem existing = cartDao.getCartItemByProductId(item.getProductId());
            if (existing != null) {
                existing.setQuantity(existing.getQuantity() + 1);
                cartDao.update(existing);
            } else {
                item.setQuantity(1);
                cartDao.insert(item);
            }
        });
    }

    public void updateQuantity(CartItem item, int newQuantity) {
        executorService.execute(() -> {
            if (newQuantity <= 0) {
                cartDao.delete(item);
            } else {
                item.setQuantity(newQuantity);
                cartDao.update(item);
            }
        });
    }
    
    public void removeFromCart(CartItem item) {
        executorService.execute(() -> cartDao.delete(item));
    }

    public void clearCart() {
        executorService.execute(cartDao::clearCart);
    }
}
