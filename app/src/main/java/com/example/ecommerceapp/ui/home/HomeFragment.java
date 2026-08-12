package com.example.ecommerceapp.ui.home;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;
import com.example.ecommerceapp.R;
import com.example.ecommerceapp.databinding.FragmentHomeBinding;
import java.util.ArrayList;
import java.util.List;
import com.example.ecommerceapp.ui.adapters.ComingDealsAdapter;
import com.example.ecommerceapp.ui.adapters.ProductAdapter;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private HomeViewModel homeViewModel;
    private com.example.ecommerceapp.ui.adapters.HomeCategorySectionAdapter dynamicCategoryAdapter;

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        homeViewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        setupAdapters();
        observeViewModel();

        com.google.firebase.auth.FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            // Fetch username from Firestore Users collection by document id
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    .collection("Users")
                    .document(user.getUid())
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String name = documentSnapshot.getString("name");
                            if (name != null && !name.isEmpty()) {
                                binding.tvDeliverToName.setText("Deliver to " + name);
                            }
                        }
                    });
        }
        
        com.example.ecommerceapp.repository.AddressRepository addressRepository = new com.example.ecommerceapp.repository.AddressRepository(requireActivity().getApplication());
        addressRepository.getDefaultAddress().observe(getViewLifecycleOwner(), address -> {
            if (address != null) {
                binding.tvDeliverToAddress.setText(address.getTownCity() + ", " + address.getPincode());
            } else {
                binding.tvDeliverToAddress.setText("Select an address");
            }
        });
        
        binding.tvDeliverToAddress.setOnClickListener(v -> {
            startActivity(new android.content.Intent(requireContext(), com.example.ecommerceapp.ui.address.MyAddressesActivity.class));
        });

        binding.etSearch.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(requireContext(), com.example.ecommerceapp.ui.search.SearchActivity.class);
            startActivity(intent);
        });
    }

    private void setupAdapters() {
        dynamicCategoryAdapter = new com.example.ecommerceapp.ui.adapters.HomeCategorySectionAdapter();
        binding.rvDynamicCategories.setAdapter(dynamicCategoryAdapter);
    }

    private void observeViewModel() {
        homeViewModel.getDynamicCategories().observe(getViewLifecycleOwner(), sections -> {
            if (sections != null) {
                dynamicCategoryAdapter.setSections(sections);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
