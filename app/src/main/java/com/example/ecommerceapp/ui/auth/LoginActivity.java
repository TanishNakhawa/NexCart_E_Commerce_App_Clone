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
import com.example.ecommerceapp.databinding.ActivityLoginBinding;
import com.example.ecommerceapp.utils.Constants;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.tvCreateAccount.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignupActivity.class));
        });
        
        binding.btnLogin.setOnClickListener(v -> {
            loginUser();
        });
    }

    private void loginUser() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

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

        viewModel.login(email, password).observe(this, resource -> {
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

                    Toast.makeText(LoginActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                    break;
                case ERROR:
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(LoginActivity.this, "Failed to login: " + resource.message, Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }
}
