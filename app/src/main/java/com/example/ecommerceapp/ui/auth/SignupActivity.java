package com.example.ecommerceapp.ui.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ecommerceapp.MainActivity;
import com.example.ecommerceapp.databinding.ActivitySignupBinding;
import com.example.ecommerceapp.utils.Constants;

public class SignupActivity extends AppCompatActivity {

    private ActivitySignupBinding binding;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.tvLogin.setOnClickListener(v -> {
            finish();
        });

        binding.btnSignup.setOnClickListener(v -> {
            registerUser();
        });
    }

    private void registerUser() {
        String name = binding.etName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (name.isEmpty()) {
            binding.nameLayout.setError("Name is required");
            binding.nameLayout.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            binding.emailLayout.setError("Email is required");
            binding.emailLayout.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailLayout.setError("Please provide valid email");
            binding.emailLayout.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            binding.passwordLayout.setError("Password is required");
            binding.passwordLayout.requestFocus();
            return;
        }

        if (password.length() < 6) {
            binding.passwordLayout.setError("Min password length should be 6 characters");
            binding.passwordLayout.requestFocus();
            return;
        }

        viewModel.register(name, email, password).observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    binding.progressBar.setVisibility(View.VISIBLE);
                    break;
                case SUCCESS:
                    binding.progressBar.setVisibility(View.GONE);
                    SharedPreferences.Editor editor = getSharedPreferences(Constants.PREF_NAME, MODE_PRIVATE).edit();
                    editor.putBoolean(Constants.KEY_IS_LOGGED_IN, true);
                    editor.putString(Constants.KEY_USER_ID, resource.data.getUid());
                    editor.apply();

                    Toast.makeText(SignupActivity.this, "User registered successfully", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(SignupActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                    break;
                case ERROR:
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(SignupActivity.this, "Failed to register: " + resource.message, Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }
}
