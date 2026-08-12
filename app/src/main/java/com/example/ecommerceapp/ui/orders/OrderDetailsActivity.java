package com.example.ecommerceapp.ui.orders;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.bumptech.glide.Glide;
import com.example.ecommerceapp.R;
import com.example.ecommerceapp.databinding.ActivityOrderDetailsBinding;
import com.example.ecommerceapp.models.CartItem;
import com.example.ecommerceapp.models.Order;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderDetailsActivity extends AppCompatActivity {

    private ActivityOrderDetailsBinding binding;
    private OrdersViewModel viewModel;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.US);
    private Order currentOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(OrdersViewModel.class);

        setSupportActionBar(binding.toolbarOrderDetails);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbarOrderDetails.setNavigationOnClickListener(v -> onBackPressed());

        int orderId = getIntent().getIntExtra("ORDER_ID", -1);
        if (orderId == -1) {
            Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        viewModel.getOrderById(orderId).observe(this, order -> {
            if (order != null) {
                this.currentOrder = order;
                populateOrderDetails(order);
            } else {
                Toast.makeText(this, "Order not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
        
        binding.btnTrackOrder.setOnClickListener(v -> {
            Order order = viewModel.getOrderById(orderId).getValue();
            if (order != null) {
                String status = order.getStatus();
                if (status != null && !status.toLowerCase().contains("shipped") && !status.toLowerCase().contains("out for delivery") && !status.toLowerCase().contains("delivered")) {
                    Toast.makeText(OrderDetailsActivity.this, "Order is not shipped yet.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(OrderDetailsActivity.this, "Order is on its way!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(OrderDetailsActivity.this, "Order is not shipped yet.", Toast.LENGTH_LONG).show();
            }
        });
        
        binding.btnCancelOrder.setOnClickListener(v -> {
            if (currentOrder == null) return;
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Cancel Order")
                .setMessage("Are you sure you want to cancel this order?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    currentOrder.setStatus("Cancelled");
                    viewModel.updateOrder(currentOrder);
                    Toast.makeText(this, "Order cancelled successfully.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
        });
    }

    private void populateOrderDetails(Order order) {
        binding.tvOrderId.setText("Order ID: #" + order.getId());
        binding.tvOrderDate.setText("Date: " + dateFormat.format(new Date(order.getOrderDate())));
        binding.tvOrderStatus.setText("Status: " + order.getStatus());

        // Price Details
        binding.tvSubtotal.setText(String.format(Locale.US, "₹%.2f", order.getSubtotal()));
        binding.tvDeliveryFee.setText(String.format(Locale.US, "₹%.2f", order.getDeliveryFee()));
        binding.tvDiscount.setText(String.format(Locale.US, "-₹%.2f", order.getDiscount()));
        binding.tvTotalAmount.setText(String.format(Locale.US, "₹%.2f", order.getTotalAmount()));

        // Delivery Address
        if (order.getDeliveryAddress() != null && !order.getDeliveryAddress().isEmpty()) {
            binding.tvDeliveryAddress.setText(order.getDeliveryAddress());
        } else {
            binding.tvDeliveryAddress.setText("Address unavailable");
        }

        // Payment Method
        if (order.getPaymentMethod() != null && !order.getPaymentMethod().isEmpty()) {
            binding.tvPaymentMethod.setText(order.getPaymentMethod());
        } else {
            binding.tvPaymentMethod.setText("Unknown");
        }
        
        // Cancel order visibility
        if (order.getStatus() != null && (order.getStatus().toLowerCase().contains("delivered") || order.getStatus().toLowerCase().contains("cancelled"))) {
            binding.btnCancelOrder.setVisibility(View.GONE);
        } else {
            binding.btnCancelOrder.setVisibility(View.VISIBLE);
        }

        // Timeline
        updateTimeline(order.getStatus());

        // Products
        binding.llProductsContainer.removeAllViews();
        if (order.getItemsJson() != null && !order.getItemsJson().isEmpty()) {
            try {
                Gson gson = new Gson();
                Type type = new TypeToken<List<CartItem>>() {}.getType();
                List<CartItem> items = gson.fromJson(order.getItemsJson(), type);

                if (items != null && !items.isEmpty()) {
                    binding.tvProductsEmpty.setVisibility(View.GONE);
                    for (CartItem item : items) {
                        View productView = LayoutInflater.from(this).inflate(R.layout.item_order_product, binding.llProductsContainer, false);
                        
                        ImageView ivImage = productView.findViewById(R.id.ivProductImage);
                        TextView tvName = productView.findViewById(R.id.tvProductName);
                        TextView tvQty = productView.findViewById(R.id.tvProductQuantity);
                        TextView tvPrice = productView.findViewById(R.id.tvProductPrice);

                        tvName.setText(item.getProductName());
                        tvQty.setText("Qty: " + item.getQuantity());
                        tvPrice.setText(String.format(Locale.US, "₹%.2f", item.getPrice() * item.getQuantity()));

                        Glide.with(this)
                                .load(item.getProductImageUrl())
                                .into(ivImage);

                        binding.llProductsContainer.addView(productView);
                    }
                } else {
                    binding.tvProductsEmpty.setVisibility(View.VISIBLE);
                }
            } catch (Exception e) {
                binding.tvProductsEmpty.setVisibility(View.VISIBLE);
                e.printStackTrace();
            }
        } else {
            binding.tvProductsEmpty.setVisibility(View.VISIBLE);
        }
    }

    private void updateTimeline(String status) {
        if (status == null) return;
        
        String lowerStatus = status.toLowerCase();
        int activeColor = android.graphics.Color.parseColor("#F0C14B"); // using common orange from project
        int inactiveColor = android.graphics.Color.parseColor("#555555");
        int pendingColor = android.graphics.Color.parseColor("#AAAAAA");

        // Defaults
        binding.tvTimelineConfirmed.setTextColor(inactiveColor);
        binding.tvTimelineConfirmed.setText("○ Confirmed");
        binding.tvTimelineShipped.setTextColor(inactiveColor);
        binding.tvTimelineShipped.setText("○ Shipped");
        binding.tvTimelineOut.setTextColor(inactiveColor);
        binding.tvTimelineOut.setText("○ Out for Delivery");
        binding.tvTimelineDelivered.setTextColor(inactiveColor);
        binding.tvTimelineDelivered.setText("○ Delivered");

        if (lowerStatus.contains("cancelled")) {
            binding.tvTimelineConfirmed.setTextColor(android.graphics.Color.parseColor("#E53935"));
            binding.tvTimelineConfirmed.setText("✕ Cancelled");
            return;
        }

        if (lowerStatus.contains("arriving") || lowerStatus.contains("processing")) {
            binding.tvTimelineConfirmed.setTextColor(activeColor);
            binding.tvTimelineConfirmed.setText("✓ Confirmed");
            
            binding.tvTimelineShipped.setTextColor(pendingColor);
            binding.tvTimelineShipped.setText("● Shipped");
        } else if (lowerStatus.contains("shipped")) {
            binding.tvTimelineConfirmed.setTextColor(activeColor);
            binding.tvTimelineConfirmed.setText("✓ Confirmed");
            binding.tvTimelineShipped.setTextColor(activeColor);
            binding.tvTimelineShipped.setText("✓ Shipped");
            
            binding.tvTimelineOut.setTextColor(pendingColor);
            binding.tvTimelineOut.setText("● Out for Delivery");
        } else if (lowerStatus.contains("out for delivery")) {
            binding.tvTimelineConfirmed.setTextColor(activeColor);
            binding.tvTimelineConfirmed.setText("✓ Confirmed");
            binding.tvTimelineShipped.setTextColor(activeColor);
            binding.tvTimelineShipped.setText("✓ Shipped");
            binding.tvTimelineOut.setTextColor(activeColor);
            binding.tvTimelineOut.setText("✓ Out for Delivery");
            
            binding.tvTimelineDelivered.setTextColor(pendingColor);
            binding.tvTimelineDelivered.setText("● Delivered");
        } else if (lowerStatus.contains("delivered")) {
            binding.tvTimelineConfirmed.setTextColor(activeColor);
            binding.tvTimelineConfirmed.setText("✓ Confirmed");
            binding.tvTimelineShipped.setTextColor(activeColor);
            binding.tvTimelineShipped.setText("✓ Shipped");
            binding.tvTimelineOut.setTextColor(activeColor);
            binding.tvTimelineOut.setText("✓ Out for Delivery");
            binding.tvTimelineDelivered.setTextColor(activeColor);
            binding.tvTimelineDelivered.setText("✓ Delivered");
        }
    }
}
