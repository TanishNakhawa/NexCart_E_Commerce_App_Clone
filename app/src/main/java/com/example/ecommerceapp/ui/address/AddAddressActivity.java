package com.example.ecommerceapp.ui.address;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ecommerceapp.databinding.ActivityAddAddressBinding;
import com.example.ecommerceapp.models.Address;
import com.example.ecommerceapp.repository.AddressRepository;

public class AddAddressActivity extends AppCompatActivity {

    private ActivityAddAddressBinding binding;
    private AddressRepository addressRepository;
    private boolean isEditMode = false;
    private int addressId = -1;
    private Address currentAddress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddAddressBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        addressRepository = new AddressRepository(getApplication());

        isEditMode = getIntent().getBooleanExtra("IS_EDIT", false);
        addressId = getIntent().getIntExtra("ADDRESS_ID", -1);

        if (isEditMode) {
            binding.toolbarAddAddress.setTitle("Edit address");
            binding.btnCancel.setVisibility(View.GONE);
            binding.btnRemove.setVisibility(View.VISIBLE);
            binding.btnAddAddress.setText("SAVE CHANGES");
            
            if (addressId != -1) {
                addressRepository.getAddressById(addressId).observe(this, address -> {
                    if (address != null) {
                        currentAddress = address;
                        populateFields(address);
                    }
                });
            }
        } else {
            binding.toolbarAddAddress.setTitle("Add a new address");
            binding.btnCancel.setVisibility(View.VISIBLE);
            binding.btnRemove.setVisibility(View.GONE);
            binding.btnAddAddress.setText("ADD ADDRESS");
        }

        binding.btnCancel.setOnClickListener(v -> finish());
        binding.btnRemove.setOnClickListener(v -> showRemoveConfirmation());
        binding.toolbarAddAddress.setNavigationOnClickListener(v -> finish());

        // Setup Spinners
        String[] countries = {"India"};
        binding.spinnerCountry.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, countries));

        String[] states = {"Maharashtra", "Delhi", "Karnataka", "Tamil Nadu", "Gujarat", "Other"};
        binding.spinnerState.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, states));

        binding.btnAddAddress.setOnClickListener(v -> saveAddress());
    }

    private void populateFields(Address address) {
        binding.spinnerCountry.setText(address.getCountry(), false);
        binding.etFullName.setText(address.getFullName());
        binding.etMobile.setText(address.getMobileNumber());
        binding.etFlat.setText(address.getFlatHouse());
        binding.etArea.setText(address.getAreaStreet());
        binding.etLandmark.setText(address.getLandmark());
        binding.etPincode.setText(address.getPincode());
        binding.etCity.setText(address.getTownCity());
        binding.spinnerState.setText(address.getState(), false);
        binding.cbDefaultAddress.setChecked(address.isDefault());
    }

    private void saveAddress() {
        String country = binding.spinnerCountry.getText().toString();
        String fullName = binding.etFullName.getText().toString().trim();
        String mobile = binding.etMobile.getText().toString().trim();
        String flat = binding.etFlat.getText().toString().trim();
        String area = binding.etArea.getText().toString().trim();
        String landmark = binding.etLandmark.getText().toString().trim();
        String pincode = binding.etPincode.getText().toString().trim();
        String city = binding.etCity.getText().toString().trim();
        String state = binding.spinnerState.getText().toString();
        boolean isDefault = binding.cbDefaultAddress.isChecked();

        if (fullName.isEmpty() || mobile.isEmpty() || flat.isEmpty() || area.isEmpty() || pincode.isEmpty() || city.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (pincode.length() != 6) {
            Toast.makeText(this, "Pincode must be exactly 6 digits", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isEditMode && currentAddress != null) {
            currentAddress.setCountry(country);
            currentAddress.setFullName(fullName);
            currentAddress.setMobileNumber(mobile);
            currentAddress.setFlatHouse(flat);
            currentAddress.setAreaStreet(area);
            currentAddress.setLandmark(landmark);
            currentAddress.setPincode(pincode);
            currentAddress.setTownCity(city);
            currentAddress.setState(state);
            currentAddress.setDefault(isDefault);
            
            addressRepository.updateAddress(currentAddress);
            Toast.makeText(this, "Address updated successfully", Toast.LENGTH_SHORT).show();
        } else {
            Address address = new Address(country, fullName, mobile, flat, area, landmark, pincode, city, state, isDefault);
            addressRepository.insertAddress(address);
            Toast.makeText(this, "Address added successfully", Toast.LENGTH_SHORT).show();
        }
        
        finish();
    }
    
    private void showRemoveConfirmation() {
        new AlertDialog.Builder(this)
            .setTitle("Remove this address?")
            .setPositiveButton("Remove", (dialog, which) -> {
                if (currentAddress != null) {
                    addressRepository.deleteAddress(currentAddress);
                    Toast.makeText(this, "Address removed", Toast.LENGTH_SHORT).show();
                    finish();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
