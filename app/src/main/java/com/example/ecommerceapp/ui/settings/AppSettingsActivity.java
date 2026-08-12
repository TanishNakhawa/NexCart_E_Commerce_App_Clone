package com.example.ecommerceapp.ui.settings;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ecommerceapp.databinding.ActivityAppSettingsBinding;

import java.util.Random;

public class AppSettingsActivity extends AppCompatActivity {

    private ActivityAppSettingsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAppSettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbarAppSettings.setNavigationOnClickListener(v -> finish());

        // Generate random version number
        Random random = new Random();
        String randomVersion = "Version " + (random.nextInt(5) + 1) + "." + random.nextInt(10) + "." + random.nextInt(10);
        binding.tvAppVersion.setText(randomVersion);

        binding.llTerms.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Terms And Condition")
                    .setMessage("These are the basic terms and conditions of the E-Commerce application. By using this app, you agree to our policies, data collection rules, and user guidelines.")
                    .setPositiveButton("OK", null)
                    .show();
        });

        binding.llAboutApp.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("About App")
                    .setMessage("This E-Commerce app provides a seamless shopping experience with real-time product updates, secure checkout, and fast delivery tracking.")
                    .setPositiveButton("OK", null)
                    .show();
        });

        binding.llAppVersion.setOnClickListener(v -> {
            Toast.makeText(this, "Current " + randomVersion, Toast.LENGTH_SHORT).show();
        });
    }
}
