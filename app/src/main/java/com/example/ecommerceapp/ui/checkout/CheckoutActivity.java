package com.example.ecommerceapp.ui.checkout;

import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.ecommerceapp.R;
import com.example.ecommerceapp.databinding.ActivityCheckoutBinding;
import java.util.Locale;

import com.razorpay.Checkout;
import com.razorpay.PaymentData;
import com.razorpay.PaymentResultWithDataListener;
import org.json.JSONObject;

public class CheckoutActivity extends AppCompatActivity implements PaymentResultWithDataListener {

    private ActivityCheckoutBinding binding;
    private CheckoutViewModel viewModel;
    private double currentTotal = 0.0;
    private String selectedPaymentMethod = "";

    private com.example.ecommerceapp.repository.AddressRepository addressRepository;
    private String currentDeliveryAddress = null;
    private boolean isDirectBuyNowHandled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCheckoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Preload Razorpay
        Checkout.preload(getApplicationContext());

        viewModel = new ViewModelProvider(this).get(CheckoutViewModel.class);
        addressRepository = new com.example.ecommerceapp.repository.AddressRepository(getApplication());

        setSupportActionBar(binding.toolbarCheckout);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbarCheckout.setNavigationOnClickListener(v -> onBackPressed());

        viewModel.getAllCartItems().observe(this, items -> {
            if (items != null) {
                currentTotal = 0.0;
                for (var item : items) {
                    currentTotal += (item.getPrice() * item.getQuantity());
                }
                String formattedTotal = String.format(Locale.US, "₹%.2f", currentTotal);
                binding.tvSummarySubtotal.setText(formattedTotal);
                binding.tvSummaryTotal.setText(formattedTotal);
                checkAndStartDirectBuyNow();
            }
        });
        
        addressRepository.getDefaultAddress().observe(this, address -> {
            TextView tvName = findViewById(R.id.tvDeliveryName);
            TextView tvAddr = findViewById(R.id.tvDeliveryAddress);
            if (address != null) {
                tvName.setText(address.getFullName() + " (Default)");
                
                StringBuilder addressText = new StringBuilder();
                addressText.append(address.getMobileNumber()).append("\n");
                if (address.getFlatHouse() != null && !address.getFlatHouse().isEmpty()) {
                    addressText.append(address.getFlatHouse()).append("\n");
                }
                if (address.getAreaStreet() != null && !address.getAreaStreet().isEmpty()) {
                    addressText.append(address.getAreaStreet()).append("\n");
                }
                if (address.getLandmark() != null && !address.getLandmark().isEmpty()) {
                    addressText.append("Landmark: ").append(address.getLandmark()).append("\n");
                }
                addressText.append(address.getTownCity()).append(", ").append(address.getState())
                        .append(" - ").append(address.getPincode());
                        
                tvAddr.setText(addressText.toString());
                currentDeliveryAddress = address.getFullName() + "\n" + addressText.toString();
            } else {
                tvName.setText("No Default Address");
                tvAddr.setText("Please add or select a default address");
                currentDeliveryAddress = null;
            }
            checkAndStartDirectBuyNow();
        });

        binding.btnPlaceOrder.setOnClickListener(v -> handlePlaceOrder());
    }

    private void checkAndStartDirectBuyNow() {
        if (!isDirectBuyNowHandled && getIntent().getBooleanExtra("DIRECT_BUY_NOW", false)) {
            if (currentTotal > 0) {
                isDirectBuyNowHandled = true;
                getIntent().removeExtra("DIRECT_BUY_NOW");
                if (currentDeliveryAddress == null) {
                    handlePlaceOrder();
                } else {
                    selectedPaymentMethod = "Credit/Debit Card (Direct)";
                    startRazorpayPayment();
                }
            }
        }
    }

    private void handlePlaceOrder() {
        if (currentTotal <= 0) {
            Toast.makeText(this, "Your cart is empty!", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (currentDeliveryAddress == null) {
            new AlertDialog.Builder(this)
                    .setTitle("Address Required")
                    .setMessage("Please add and select a default delivery address before placing your order.")
                    .setPositiveButton("Add Address", (dialog, which) -> {
                        startActivity(new android.content.Intent(this, com.example.ecommerceapp.ui.address.MyAddressesActivity.class));
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return;
        }

        int selectedId = binding.rgPaymentMethods.getCheckedRadioButtonId();
        RadioButton selectedRadioButton = findViewById(selectedId);
        selectedPaymentMethod = selectedRadioButton != null ? selectedRadioButton.getText().toString() : "Unknown";

        if (selectedPaymentMethod.contains("Credit/Debit Card") || selectedPaymentMethod.contains("Net Banking")) {
            startRazorpayPayment();
        } else {
            // Cash on Delivery
            binding.btnPlaceOrder.setEnabled(false);
            binding.btnPlaceOrder.setText("Processing...");
            completeOrder();
        }
    }

    private void startRazorpayPayment() {
        Checkout checkout = new Checkout();
        checkout.setKeyID("rzp_test_YourTestKeyIDHere"); 
        
        try {
            JSONObject options = new JSONObject();
            options.put("name", "NexCart");
            options.put("description", "Order Payment");
            options.put("theme.color", "#FF9900");
            options.put("currency", "INR");
            options.put("amount", Math.round(currentTotal * 100)); // Amount in cents/paise
            
            JSONObject retryObj = new JSONObject();
            retryObj.put("enabled", true);
            retryObj.put("max_count", 4);
            options.put("retry", retryObj);

            checkout.open(this, options);
        } catch (Exception e) {
            Toast.makeText(this, "Error in payment: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    public void onPaymentSuccess(String s, PaymentData paymentData) {
        Toast.makeText(this, "Payment Successful: " + s, Toast.LENGTH_SHORT).show();
        completeOrder();
    }

    @Override
    public void onPaymentError(int i, String s, PaymentData paymentData) {
        Toast.makeText(this, "Payment Failed: " + s, Toast.LENGTH_SHORT).show();
        binding.btnPlaceOrder.setEnabled(true);
        binding.btnPlaceOrder.setText("Place Order");
    }

    private void completeOrder() {
        viewModel.placeOrder(currentTotal, selectedPaymentMethod, currentDeliveryAddress);
            
        new AlertDialog.Builder(this)
                .setTitle("Order Placed Successfully")
                .setMessage("Thank you for your purchase! Your order will be shipped soon.")
                .setPositiveButton("OK", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }
}
