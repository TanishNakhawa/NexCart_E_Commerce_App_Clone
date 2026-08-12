package com.example.ecommerceapp.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.ecommerceapp.db.AppDatabase;
import com.example.ecommerceapp.db.OrderDao;
import com.example.ecommerceapp.models.Order;
import java.util.List;
import java.util.concurrent.ExecutorService;

public class OrderRepository {
    private final OrderDao orderDao;
    private final ExecutorService executorService;

    public OrderRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        orderDao = db.orderDao();
        executorService = AppDatabase.databaseWriteExecutor;
    }

    public LiveData<List<Order>> getAllOrders() {
        return orderDao.getAllOrders();
    }

    public LiveData<Order> getOrderById(int orderId) {
        return orderDao.getOrderById(orderId);
    }

    public void insertOrder(Order order) {
        executorService.execute(() -> orderDao.insertOrder(order));
    }

    public void updateOrder(Order order) {
        executorService.execute(() -> orderDao.updateOrder(order));
    }

    public void clearOrders() {
        executorService.execute(() -> orderDao.deleteAllOrders());
    }
}
