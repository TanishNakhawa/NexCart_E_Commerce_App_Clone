package com.example.ecommerceapp.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.ecommerceapp.models.Order;
import java.util.List;

@Dao
public interface OrderDao {
    @Insert
    void insertOrder(Order order);

    @androidx.room.Update
    void updateOrder(Order order);

    @Query("SELECT * FROM orders ORDER BY id DESC")
    LiveData<List<Order>> getAllOrders();

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    LiveData<Order> getOrderById(int orderId);

    @Query("DELETE FROM orders")
    void deleteAllOrders();
}
