package com.example.ecommerceapp.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.ecommerceapp.repository.AuthRepository;
import com.example.ecommerceapp.utils.Resource;
import com.google.firebase.auth.FirebaseUser;

public class AuthViewModel extends ViewModel {

    private final AuthRepository repository;

    public AuthViewModel() {
        this.repository = new AuthRepository();
    }

    public LiveData<Resource<FirebaseUser>> login(String email, String password) {
        return repository.login(email, password);
    }

    public LiveData<Resource<FirebaseUser>> register(String name, String email, String password) {
        return repository.register(name, email, password);
    }
}
