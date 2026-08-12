package com.example.ecommerceapp.ui.cart;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.ecommerceapp.databinding.FragmentCartBinding;
import com.example.ecommerceapp.models.CartItem;
import com.example.ecommerceapp.ui.adapters.CartItemAdapter;
import java.util.Locale;

public class CartFragment extends Fragment implements CartItemAdapter.CartItemClickListener {

    private FragmentCartBinding binding;
    private CartViewModel cartViewModel;
    private CartItemAdapter adapter;

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCartBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        cartViewModel = new ViewModelProvider(this).get(CartViewModel.class);
        
        adapter = new CartItemAdapter(this);
        binding.rvCartItems.setAdapter(adapter);
        
        cartViewModel.getAllCartItems().observe(getViewLifecycleOwner(), items -> {
            adapter.setCartItems(items);
            cartViewModel.calculateSubtotal(items);
            
            if (items == null || items.isEmpty()) {
                binding.btnCheckout.setEnabled(false);
                binding.tvEmptyCart.setVisibility(View.VISIBLE);
                binding.rvCartItems.setVisibility(View.GONE);
            } else {
                binding.btnCheckout.setEnabled(true);
                binding.tvEmptyCart.setVisibility(View.GONE);
                binding.rvCartItems.setVisibility(View.VISIBLE);
            }
        });

        cartViewModel.getSubtotal().observe(getViewLifecycleOwner(), total -> {
            binding.tvSubtotal.setText(String.format(Locale.US, "₹%.2f", total));
        });

        binding.btnCheckout.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), com.example.ecommerceapp.ui.checkout.CheckoutActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public void onIncreaseQuantity(CartItem item) {
        cartViewModel.increaseQuantity(item);
    }

    @Override
    public void onDecreaseQuantity(CartItem item) {
        cartViewModel.decreaseQuantity(item);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
