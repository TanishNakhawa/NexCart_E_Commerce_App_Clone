package com.example.ecommerceapp.ui.orders;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.appcompat.app.AlertDialog;
import com.example.ecommerceapp.databinding.FragmentOrdersBinding;
import com.example.ecommerceapp.ui.adapters.OrderAdapter;

public class OrdersFragment extends Fragment {

    private FragmentOrdersBinding binding;
    private OrdersViewModel ordersViewModel;
    private OrderAdapter adapter;

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentOrdersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        ordersViewModel = new ViewModelProvider(this).get(OrdersViewModel.class);
        
        adapter = new OrderAdapter();
        binding.rvOrders.setAdapter(adapter);
        
        ordersViewModel.getAllOrders().observe(getViewLifecycleOwner(), orders -> {
            if (orders != null) {
                adapter.setOrders(orders);
                if (orders.isEmpty()) {
                    binding.tvEmptyOrders.setVisibility(View.VISIBLE);
                    binding.rvOrders.setVisibility(View.GONE);
                } else {
                    binding.tvEmptyOrders.setVisibility(View.GONE);
                    binding.rvOrders.setVisibility(View.VISIBLE);
                }
            }
        });

        binding.btnClearOrders.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                .setTitle("Clear Order History")
                .setMessage("Do you want to clear the history? If yes, then the history will not be available.")
                .setPositiveButton("Yes", (dialog, which) -> {
                    ordersViewModel.clearOrders();
                })
                .setNegativeButton("No", null)
                .show();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
