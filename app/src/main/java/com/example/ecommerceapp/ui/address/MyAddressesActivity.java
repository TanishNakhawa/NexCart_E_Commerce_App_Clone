package com.example.ecommerceapp.ui.address;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.ecommerceapp.databinding.ActivityMyAddressesBinding;
import com.example.ecommerceapp.repository.AddressRepository;
import com.example.ecommerceapp.ui.adapters.AddressAdapter;

public class MyAddressesActivity extends AppCompatActivity {

    private ActivityMyAddressesBinding binding;
    private AddressRepository addressRepository;
    private AddressAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyAddressesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        addressRepository = new AddressRepository(getApplication());

        setSupportActionBar(binding.toolbarMyAddresses);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbarMyAddresses.setNavigationOnClickListener(v -> finish());

        setupRecyclerView();
        observeAddresses();

        binding.btnAddNewAddress.setOnClickListener(v -> {
            startActivity(new Intent(this, AddAddressActivity.class));
        });
    }

    private void setupRecyclerView() {
        adapter = new AddressAdapter(
            address -> {
                addressRepository.setAsDefault(address.getId());
                Toast.makeText(MyAddressesActivity.this, "Default address updated", Toast.LENGTH_SHORT).show();
            },
            address -> {
                android.content.Intent intent = new android.content.Intent(MyAddressesActivity.this, AddAddressActivity.class);
                intent.putExtra("ADDRESS_ID", address.getId());
                intent.putExtra("IS_EDIT", true);
                startActivity(intent);
            }
        );
        binding.rvAddresses.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAddresses.setAdapter(adapter);
    }

    private void observeAddresses() {
        addressRepository.getAllAddresses().observe(this, addresses -> {
            if (addresses != null && !addresses.isEmpty()) {
                binding.rvAddresses.setVisibility(View.VISIBLE);
                binding.tvNoAddress.setVisibility(View.GONE);
                adapter.setAddresses(addresses);
            } else {
                binding.rvAddresses.setVisibility(View.GONE);
                binding.tvNoAddress.setVisibility(View.VISIBLE);
            }
        });
    }
}
