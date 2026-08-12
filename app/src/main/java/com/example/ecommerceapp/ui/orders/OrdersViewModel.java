package com.example.ecommerceapp.ui.orders;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.ecommerceapp.models.Order;
import com.example.ecommerceapp.repository.OrderRepository;
import java.util.List;

public class OrdersViewModel extends AndroidViewModel {
    private final OrderRepository repository;
    private final LiveData<List<Order>> allOrders;

    public OrdersViewModel(@NonNull Application application) {
        super(application);
        repository = new OrderRepository(application);
        allOrders = repository.getAllOrders();
    }

    public LiveData<List<Order>> getAllOrders() {
        return allOrders;
    }

    public LiveData<Order> getOrderById(int orderId) {
        return repository.getOrderById(orderId);
    }

    public void clearOrders() {
        repository.clearOrders();
    }

    public void updateOrder(Order order) {
        repository.updateOrder(order);
    }
}
