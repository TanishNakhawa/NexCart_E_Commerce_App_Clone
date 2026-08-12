package com.example.ecommerceapp.ui.checkout;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.ecommerceapp.models.CartItem;
import com.example.ecommerceapp.models.Order;
import com.example.ecommerceapp.repository.CartRepository;
import com.example.ecommerceapp.repository.OrderRepository;
import java.util.List;

import com.google.gson.Gson;

public class CheckoutViewModel extends AndroidViewModel {
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final LiveData<List<CartItem>> allCartItems;
    private final Gson gson = new Gson();

    public CheckoutViewModel(@NonNull Application application) {
        super(application);
        cartRepository = new CartRepository(application);
        orderRepository = new OrderRepository(application);
        allCartItems = cartRepository.getAllCartItems();
    }

    public LiveData<List<CartItem>> getAllCartItems() {
        return allCartItems;
    }

    public void placeOrder(double totalAmount, String paymentMethod, String deliveryAddress) {
        Order order = new Order();
        
        double deliveryFee = 40.0;
        double discount = 0.0;
        double subtotal = totalAmount; 
        
        List<CartItem> currentItems = allCartItems.getValue();
        if (currentItems != null) {
            String itemsJson = gson.toJson(currentItems);
            order.setItemsJson(itemsJson);
            
            subtotal = 0; // this will be the original subtotal
            discount = 0;
            
            for(CartItem item : currentItems) {
                double itemOriginal = item.getOriginalPrice() > 0 ? item.getOriginalPrice() : item.getPrice();
                double itemDiscountPerc = item.getDiscountPercentage();
                double itemDiscountAmt = (itemOriginal * itemDiscountPerc) / 100.0;
                
                subtotal += (itemOriginal * item.getQuantity());
                discount += (itemDiscountAmt * item.getQuantity());
            }
            totalAmount = subtotal - discount + deliveryFee;
        }

        order.setTotalAmount(totalAmount);
        order.setSubtotal(subtotal);
        order.setDeliveryFee(deliveryFee);
        order.setDiscount(discount);
        order.setPaymentMethod(paymentMethod);
        order.setDeliveryAddress(deliveryAddress);
        
        int randomDays = new java.util.Random().nextInt(4) + 2; // Random 2 to 5 days
        order.setStatus("Arriving in " + randomDays + " days");
        
        order.setOrderDate(System.currentTimeMillis());

        orderRepository.insertOrder(order);
        cartRepository.clearCart();
    }
}
